// package zjx.freelancer.petcare.config;

// import io.opentelemetry.api.OpenTelemetry;
// import io.opentelemetry.api.common.Attributes;
// import io.opentelemetry.api.trace.Tracer;
// import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
// import io.opentelemetry.context.propagation.ContextPropagators;
// import io.opentelemetry.sdk.OpenTelemetrySdk;
// import io.opentelemetry.sdk.resources.Resource;
// import io.opentelemetry.sdk.trace.SdkTracerProvider;
// import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
// import io.opentelemetry.semconv.ResourceAttributes;
// import jakarta.enterprise.context.ApplicationScoped;
// import jakarta.enterprise.inject.Produces;
// import lombok.extern.slf4j.Slf4j;
// import org.eclipse.microprofile.config.inject.ConfigProperty;

// /**
//  * OpenTelemetry 配置类
//  * 用于自定义链路追踪配置
//  */
// @ApplicationScoped
// @Slf4j
// public class OpenTelemetryConfig {

//     @ConfigProperty(name = "quarkus.application.name", defaultValue = "petcare-server")
//     String serviceName;

//     /**
//      * 创建自定义的 OpenTelemetry 实例（可选）
//      * 如果不需要自定义，可以删除此方法，使用 Quarkus 默认配置
//      */
//     // @Produces
//     // @ApplicationScoped
//     // public OpenTelemetry createOpenTelemetry() {
//     //     Resource resource = Resource.getDefault()
//     //         .merge(Resource.create(Attributes.of(
//     //             ResourceAttributes.SERVICE_NAME, serviceName,
//     //             ResourceAttributes.SERVICE_VERSION, "1.0.0"
//     //         )));
//     //
//     //     SdkTracerProvider tracerProvider = SdkTracerProvider.builder()
//     //         .setResource(resource)
//     //         .build();
//     //
//     //     return OpenTelemetrySdk.builder()
//     //         .setTracerProvider(tracerProvider)
//     //         .setPropagators(ContextPropagators.create(W3CTraceContextPropagator.getInstance()))
//     //         .build();
//     // }

//     /**
//      * 获取 Tracer 实例的示例方法
//      * 在服务类中可以通过注入使用
//      */
//     // @Produces
//     // @ApplicationScoped
//     // public Tracer createTracer(OpenTelemetry openTelemetry) {
//     //     return openTelemetry.getTracer(serviceName);
//     // }
// }

