package flow;

import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.sdk.trace.*;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.api.common.*;
import java.util.*;

/** 매장 트래픽 없이도 관제 수집 경로를 확인하도록 합성 지연과 표본 수를 명시한다. */
public class ObserveLab {
    /** 가상 DB 병목을 주입한 뒤 실제 경과 시간으로 경보를 평가한다. */
    public static void main(String[] args)throws Exception{
        var exporter=OtlpHttpSpanExporter.builder().setEndpoint("http://lgtm:4318/v1/traces").build();
        try(var sdk=SdkTracerProvider.builder().setResource(Resource.create(Attributes.of(AttributeKey.stringKey("service.name"),"observe-lab")))
            .addSpanProcessor(SimpleSpanProcessor.create(exporter)).build()){
            var monitor=new ObserveFlow();
            for(int i=0;i<20;i++){
                var span=sdk.get("lab").spanBuilder("synthetic-db").startSpan();
                long start=System.nanoTime();
                Thread.sleep(i>=18?600:10);
                int ms=(int)((System.nanoTime()-start)/1000000);
                monitor.trace(span.getSpanContext().getTraceId(),Map.of("synthetic-db",ms));
                span.end();
            }
            var r=monitor.report();
            System.out.printf("samples=20 p95=%s p99=%s alarm=%s%n",r.get("p95"),r.get("p99"),r.get("alarm"));
        }
    }
}
