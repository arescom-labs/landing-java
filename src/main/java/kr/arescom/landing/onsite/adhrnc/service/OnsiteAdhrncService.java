package kr.arescom.landing.onsite.adhrnc.service;

import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kr.arescom.landing.core.config.LandingProperties;
import kr.arescom.landing.core.config.LandingProperties.ScanKey;
import kr.arescom.landing.core.util.QrCodeGenerator;
import kr.arescom.landing.onsite.adhrnc.mapper.OnsiteAdhrncMapper;
import kr.arescom.landing.onsite.adhrnc.vo.OnsiteAdhrncVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 현장등록 (기존 LandingQR MainController insertResveInfo / selectResveInfo 이관)
 *
 * 참가자 구분값(scanKey, project.ts → landing.scan-key)
 *   phone : 휴대폰 번호(숫자만)로 중복 확인 · QR 내용 · QR 다시 보기 (기존 방식)
 *   email : 이메일로 중복 확인 · QR 내용 · QR 다시 보기 (휴대폰을 받지 않는 행사)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OnsiteAdhrncService {

	private static final Pattern PHONE = Pattern.compile("^01[016789]\\d{7,8}$");
	private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");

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

	public ScanKey scanKey() {
		return landingProperties.scanKey();
	}

	/** 요청에서 참가자 구분값 꺼내기 (휴대폰: 숫자만, 이메일: 앞뒤 공백 제거) */
	public String keyOf(OnsiteAdhrncVO vo) {
		return scanKey() == ScanKey.EMAIL ? trim(vo.getEmail()) : digits(vo.getMoblphon());
	}

	/** 구분값 형식 확인 */
	public boolean isValidKey(String key) {
		return (scanKey() == ScanKey.EMAIL ? EMAIL : PHONE).matcher(key).matches();
	}

	/** 화면 안내용 구분값 이름 */
	public String keyLabel() {
		return scanKey() == ScanKey.EMAIL ? "이메일" : "휴대폰 번호";
	}

	/** 현장등록: 중복 확인 → 저장 → QR 생성 */
	@Transactional
	public Result regist(OnsiteAdhrncVO vo) {
		Integer eventId = resolveEventId();
		if (eventId == null) {
			return Result.of(Status.NO_EVENT);
		}

		String key = keyOf(vo);
		int exists = scanKey() == ScanKey.EMAIL
				? onsiteMapper.selectCountByEmail(eventId, key)
				: onsiteMapper.selectCountByPhone(eventId, key);
		if (exists > 0) {
			return Result.of(Status.EXIST);
		}

		String phone = digits(vo.getMoblphon());
		vo.setEventId(eventId);
		vo.setMoblphon(phone.isEmpty() ? null : phone);
		vo.setEmail(emptyToNull(trim(vo.getEmail())));
		vo.setBrcdData(key); // QR 내용 = 참가자 구분값 (휴대폰 또는 이메일)

		if (onsiteMapper.insertOnsite(vo) == 0) {
			return Result.of(Status.NO_EVENT);
		}

		return new Result(Status.SUCCESS, qrCodeGenerator.toBase64Png(key), vo.getAdhrncNm());
	}

	/** QR 다시 보기: 현재 행사에서 성함 + 구분값(휴대폰 또는 이메일)으로 조회 */
	@Transactional(readOnly = true)
	public Result findQr(OnsiteAdhrncVO vo) {
		Integer eventId = resolveEventId();
		if (eventId == null) {
			return Result.of(Status.NO_EVENT);
		}

		String adhrncNm = vo.getAdhrncNm().trim();
		String key = keyOf(vo);
		OnsiteAdhrncVO found = scanKey() == ScanKey.EMAIL
				? onsiteMapper.selectByNameAndEmail(eventId, adhrncNm, key)
				: onsiteMapper.selectByNameAndPhone(eventId, adhrncNm, key);
		if (found == null) {
			return Result.of(Status.NOT_FOUND);
		}

		// 저장된 QR 내용(BRCD_DATA)으로 QR 생성. 예전 데이터에 없으면 구분값으로
		String qrData = found.getBrcdData() != null && !found.getBrcdData().isBlank()
				? found.getBrcdData()
				: (scanKey() == ScanKey.EMAIL ? found.getEmail() : found.getMoblphon());
		return new Result(Status.SUCCESS, qrCodeGenerator.toBase64Png(qrData), found.getAdhrncNm());
	}

	public static String digits(String value) {
		return value == null ? "" : value.replaceAll("\\D", "");
	}

	private static String trim(String value) {
		return value == null ? "" : value.trim();
	}

	private static String emptyToNull(String value) {
		return value == null || value.isEmpty() ? null : value;
	}
}
