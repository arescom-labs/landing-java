package kr.arescom.landing.advance.admin.mng.dto;

import java.util.List;

import kr.arescom.landing.advance.admin.mng.vo.AdhrncMngSearchVO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExcelDownloadRequest {

    private AdhrncMngSearchVO searchVO;

    private List<ExcelColumnDto> columns;
}