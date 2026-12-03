package kr.arescom.landing.advance.admin.mng.vo;

import java.util.List;

import kr.arescom.landing.advance.adhrnc.vo.AdvanceAdhrncVO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdhrncMngListResponseVO {

    private List<AdvanceAdhrncVO> list;
    private int totalCount;
}