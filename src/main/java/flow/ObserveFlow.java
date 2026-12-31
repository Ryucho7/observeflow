package flow;

import java.util.*;

/** 같은 요청의 직렬 처리 구간을 묶고 최근 표본의 지연 분포를 계산한다. */
public final class ObserveFlow {
    private final List<Integer> durations=new ArrayList<>();
    private final List<Map<String,Object>> spans=new ArrayList<>();

    /** 실습에서는 겹치지 않는 구간만 더한다. 실제 병렬 트레이스는 루트의 경과 시간을 읽는다. */
    public void trace(String traceId,Map<String,Integer> stages){
        int total=0;
        for(var part:stages.entrySet()){
            if(part.getValue()<0)throw new IllegalArgumentException();
            spans.add(Map.of("id",traceId,"service",part.getKey(),"start",total,"ms",part.getValue()));
            total+=part.getValue();
        }
        durations.add(total);
    }
    /** 최근접 순위 방식으로 1부터 시작하는 순번을 배열 인덱스로 변환한다. */
    public int percentile(int p){
        if(p<1||p>100||durations.isEmpty())throw new IllegalArgumentException();
        return durations.stream().sorted().toList().get((durations.size()*p+99)/100-1);
    }
    /** 표본이 없으면 지연이 0이라고 단정하지 않는다. */
    public Map<String,Object> report(){
        if(durations.isEmpty())return Map.of("samples",0,"spans",List.of());
        return Map.of("p95",percentile(95),"p99",percentile(99),"alarm",percentile(95)>500,
            "samples",durations.size(),"spans",spans);
    }
}
