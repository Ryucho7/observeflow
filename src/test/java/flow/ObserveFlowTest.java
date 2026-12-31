package flow;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** 외부 인프라 없이 ObserveFlow 장애와 복구 결과를 검증한다. */
class ObserveFlowTest {

    /** 드문 지연 한 건이 상위 1%와 5% 지표에 미치는 차이를 검증한다. */
    @Test void tail(){
        var o=new ObserveFlow();assertThrows(IllegalArgumentException.class,()->o.percentile(95));
        for(int i=1;i<=99;i++)o.trace("t"+i,Map.of("db",i));
        o.trace("last",Map.of("db",5000));
        assertEquals(95,o.percentile(95));assertEquals(99,o.percentile(99));
        assertEquals(false,o.report().get("alarm"));
    }
}
