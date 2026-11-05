package com.example.orders.infrastructure.config;

import com.example.orders.application.port.in.CancelOrderUseCase;
import com.example.orders.application.port.in.ConfirmOrderUseCase;
import com.example.orders.application.port.in.CreateOrderUseCase;
import com.example.orders.application.port.in.GetOrderUseCase;
import com.example.orders.application.port.out.OrderNotificationPort;
import com.example.orders.application.port.out.OrderRepositoryPort;
import com.example.orders.application.service.CancelOrderService;
import com.example.orders.application.service.ConfirmOrderService;
import com.example.orders.application.service.CreateOrderService;
import com.example.orders.application.service.GetOrderService;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.interceptor.DefaultTransactionAttribute;
import org.springframework.transaction.interceptor.MatchAlwaysTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;

/**
 * [CAPA] Infraestructura
 * [ROL]  Configuración: "cablea" los casos de uso (Composition Root)
 * [PUEDE DEPENDER DE] Todo: es el único lugar que conoce a la vez el núcleo y los adaptadores.
 *
 * <p>En la versión NÚCLEO PURO los servicios de aplicación no llevan {@code @Service} ni
 * {@code @Transactional}: son clases Java normales. Esta clase hace a mano lo que antes hacían
 * las anotaciones:</p>
 * <ol>
 *   <li><b>Crea</b> cada servicio pasándole sus puertos de salida (inyección por constructor, sin magia).</li>
 *   <li><b>Lo envuelve en una transacción</b> desde fuera, con un proxy de Spring AOP.
 *       El caso de uso ni sabe que existen las transacciones.</li>
 *   <li><b>Lo publica como bean</b> con el tipo del PUERTO DE ENTRADA, que es lo único que
 *       conocen los adaptadores primarios (el controller, el DemoDataLoader…).</li>
 * </ol>
 */
@Configuration
public class UseCaseConfig {

    private final TransactionInterceptor readWriteTransaction;
    private final TransactionInterceptor readOnlyTransaction;

    public UseCaseConfig(PlatformTransactionManager transactionManager) {
        this.readWriteTransaction = new TransactionInterceptor(transactionManager,
                new MatchAlwaysTransactionAttributeSource());

        DefaultTransactionAttribute readOnly = new DefaultTransactionAttribute();
        readOnly.setReadOnly(true);
        MatchAlwaysTransactionAttributeSource readOnlySource = new MatchAlwaysTransactionAttributeSource();
        readOnlySource.setTransactionAttribute(readOnly);
        this.readOnlyTransaction = new TransactionInterceptor(transactionManager, readOnlySource);
    }

    @Bean
    public CreateOrderUseCase createOrderUseCase(OrderRepositoryPort orderRepository) {
        return transactional(CreateOrderUseCase.class,
                new CreateOrderService(orderRepository), readWriteTransaction);
    }

    @Bean
    public GetOrderUseCase getOrderUseCase(OrderRepositoryPort orderRepository) {
        return transactional(GetOrderUseCase.class,
                new GetOrderService(orderRepository), readOnlyTransaction);
    }

    @Bean
    public ConfirmOrderUseCase confirmOrderUseCase(OrderRepositoryPort orderRepository,
                                                   OrderNotificationPort orderNotification) {
        return transactional(ConfirmOrderUseCase.class,
                new ConfirmOrderService(orderRepository, orderNotification), readWriteTransaction);
    }

    @Bean
    public CancelOrderUseCase cancelOrderUseCase(OrderRepositoryPort orderRepository,
                                                 OrderNotificationPort orderNotification) {
        return transactional(CancelOrderUseCase.class,
                new CancelOrderService(orderRepository, orderNotification), readWriteTransaction);
    }

    /** Envuelve el caso de uso en un proxy que abre la transacción, llama al servicio y hace commit/rollback. */
    private static <T> T transactional(Class<T> inputPort, T useCase, TransactionInterceptor transaction) {
        ProxyFactory proxyFactory = new ProxyFactory(useCase);
        proxyFactory.addAdvice(transaction);
        return inputPort.cast(proxyFactory.getProxy());
    }
}
