package kr.arescom.landing.advance.admin.mng.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdhrncMngSearchVO {
    private String keyword;
    private String sortType;

    // 행사 ID: 서버 설정값(landing.event-id)으로 덮어씀. 화면 값은 쓰지 않음
    private Integer eventId;

    private Integer page = 1;
    private Integer pageSize = 15;

    public int getOffset() {
        return (Math.max(page, 1) - 1) * Math.max(pageSize, 1);
    }
}
