package zjx.freelancer.petcare.utils;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class OkHttpUtils {
    

    public static OkHttpClient getYsOkHttpClient() {
        return new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(300, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .dispatcher(new okhttp3.Dispatcher(Executors.newCachedThreadPool()))
            .connectionPool(new okhttp3.ConnectionPool(5, 5, TimeUnit.MINUTES))
            .addInterceptor(new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request request = chain.request();
                    log.info("Ys request: {} {} {}", request.method(), request.url(), request.body());
                    Response response = chain.proceed(request);
                    log.info("Ys response: {} {}", response.code(), response.body().string());
                    return response;
                }
            })
            .build();
    }
}
