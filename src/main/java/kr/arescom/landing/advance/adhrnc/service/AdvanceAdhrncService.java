package kr.arescom.landing.advance.adhrnc.service;

import org.springframework.stereotype.Service;

import kr.arescom.landing.advance.adhrnc.mapper.AdvanceAdhrncMapper;
import kr.arescom.landing.advance.adhrnc.vo.AdvanceAdhrncVO;
import kr.arescom.landing.core.config.LandingProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor 
public class AdvanceAdhrncService {
	private final AdvanceAdhrncMapper adhrncMapper;
	private final LandingProperties landingProperties;

	public int insertAdhrnc(AdvanceAdhrncVO vo) {
		// 행사 ID는 화면 값이 아니라 설정값(landing.event-id) 사용
		vo.setEventId(String.valueOf(landingProperties.requireEventId()));
		return adhrncMapper.insertAdhrnc(vo);
	}

}
