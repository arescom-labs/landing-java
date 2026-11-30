package kr.arescom.landing.adhrnc.service;

import org.springframework.stereotype.Service;

import kr.arescom.landing.adhrnc.mapper.AdhrncMapper;
import kr.arescom.landing.adhrnc.vo.AdhrncVO;
import kr.arescom.landing.core.config.LandingProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor 
public class AdhrncService {
	private final AdhrncMapper adhrncMapper;
	private final LandingProperties landingProperties;

	public int insertAdhrnc(AdhrncVO vo) {
		// 행사 ID는 화면 값이 아니라 설정값(landing.event-id) 사용
		vo.setEventId(String.valueOf(landingProperties.eventId()));
		return adhrncMapper.insertAdhrnc(vo);
	}

}
