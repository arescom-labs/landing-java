package kr.arescom.landing.onsite.adhrnc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kr.arescom.landing.core.config.LandingProperties;
import kr.arescom.landing.core.util.QrCodeGenerator;
import kr.arescom.landing.onsite.adhrnc.mapper.OnsiteAdhrncMapper;
import kr.arescom.landing.onsite.adhrnc.vo.OnsiteAdhrncVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 현장등록 (기존 LandingQR MainController insertResveInfo / selectResveInfo 이관)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OnsiteAdhrncService {

	private final OnsiteAdhrncMapper onsiteMapper;
	private final QrCodeGenerator qrCodeGenerator;
	private final LandingProperties landingProperties;

	/** 행사 ID: project.ts(landing.event-id)에 있으면 그 값, 없으면 사용 중(USE_AT='Y')인 행사 */
	private Integer resolveEventId() {
		Integer configured = landingProperties.eventId();
		return configured != null ? configured : onsiteMapper.selectActiveEventId();
	}

	/** 처리 결과 */
	public enum Status { SUCCESS, EXIST, NOT_FOUND, NO_EVENT }

	public record Result(Status status, String qrCode, String adhrncNm) {
		static Result of(Status status) {
			return new Result(status, null, null);
		}
	}

	/** 현장등록: 중복 확인 → 저장 → QR 생성 */
	@Transactional
	public Result regist(OnsiteAdhrncVO vo) {
		Integer eventId = resolveEventId();
		if (eventId == null) {
			return Result.of(Status.NO_EVENT);
		}

		String phone = digits(vo.getMoblphon());
		if (onsiteMapper.selectCountByPhone(eventId, phone) > 0) {
			return Result.of(Status.EXIST);
		}

		vo.setEventId(eventId);
		vo.setMoblphon(phone);
		vo.setBrcdData(phone); // 기존과 같이 QR 내용 = 휴대폰 번호

		if (onsiteMapper.insertOnsite(vo) == 0) {
			return Result.of(Status.NO_EVENT);
		}

		return new Result(Status.SUCCESS, qrCodeGenerator.toBase64Png(phone), vo.getAdhrncNm());
	}

	/** QR 다시 보기: 현재 행사에서 성함 + 휴대폰 번호로 조회 */
	@Transactional(readOnly = true)
	public Result findQr(String adhrncNm, String moblphon) {
		Integer eventId = resolveEventId();
		if (eventId == null) {
			return Result.of(Status.NO_EVENT);
		}

		OnsiteAdhrncVO found = onsiteMapper.selectByNameAndPhone(eventId, adhrncNm.trim(), digits(moblphon));
		if (found == null) {
			return Result.of(Status.NOT_FOUND);
		}

		// 기존과 같이 저장된 휴대폰 번호로 QR 생성
		return new Result(Status.SUCCESS, qrCodeGenerator.toBase64Png(found.getMoblphon()), found.getAdhrncNm());
	}

	public static String digits(String value) {
		return value == null ? "" : value.replaceAll("\\D", "");
	}
}
