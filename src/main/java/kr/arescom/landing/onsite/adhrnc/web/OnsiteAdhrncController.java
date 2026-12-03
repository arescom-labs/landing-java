package kr.arescom.landing.onsite.adhrnc.web;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.arescom.landing.onsite.adhrnc.service.OnsiteAdhrncService;
import kr.arescom.landing.onsite.adhrnc.service.OnsiteAdhrncService.Result;
import kr.arescom.landing.onsite.adhrnc.vo.OnsiteAdhrncVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 현장등록 API
 *
 * POST /api/portal/onsite/regist  → { result: S | exist | F, qrCode, adhrncNm, msg }
 * POST /api/portal/onsite/qr      → { result: S | N | F, qrCode, adhrncNm, msg }
 */
@Slf4j
@RestController
@RequestMapping("/api/portal/onsite")
@RequiredArgsConstructor
public class OnsiteAdhrncController {

	private static final Pattern PHONE = Pattern.compile("^01[016789]\\d{7,8}$");

	private final OnsiteAdhrncService service;

	@PostMapping("/regist")
	public ResponseEntity<Map<String, Object>> regist(@RequestBody OnsiteAdhrncVO vo) {
		Map<String, Object> response = new HashMap<>();

		if (isBlank(vo.getAdhrncNm()) || !PHONE.matcher(OnsiteAdhrncService.digits(vo.getMoblphon())).matches()) {
			return fail(response, "성함과 휴대폰 번호를 확인해 주세요.");
		}

		try {
			Result result = service.regist(vo);
			switch (result.status()) {
				case SUCCESS -> {
					response.put("result", "S");
					response.put("qrCode", result.qrCode());
					response.put("adhrncNm", result.adhrncNm());
					response.put("msg", "현장 등록이 완료되었습니다.");
				}
				case EXIST -> {
					response.put("result", "exist");
					response.put("msg", "이미 등록된 휴대폰 번호입니다.");
				}
				default -> {
					return fail(response, "진행 중인 행사가 없습니다. 등록데스크에 문의해 주세요.");
				}
			}
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			log.error("현장등록 실패", e);
			return fail(response, "현장 등록 중 오류가 발생했습니다. 등록데스크에 문의해 주세요.");
		}
	}

	@PostMapping("/qr")
	public ResponseEntity<Map<String, Object>> qr(@RequestBody OnsiteAdhrncVO vo) {
		Map<String, Object> response = new HashMap<>();

		if (isBlank(vo.getAdhrncNm()) || !PHONE.matcher(OnsiteAdhrncService.digits(vo.getMoblphon())).matches()) {
			return fail(response, "성함과 휴대폰 번호를 확인해 주세요.");
		}

		try {
			Result result = service.findQr(vo.getAdhrncNm(), vo.getMoblphon());
			switch (result.status()) {
				case SUCCESS -> {
					response.put("result", "S");
					response.put("qrCode", result.qrCode());
					response.put("adhrncNm", result.adhrncNm());
				}
				case NOT_FOUND -> {
					response.put("result", "N");
					response.put("msg", "등록된 정보가 없습니다.");
				}
				default -> {
					return fail(response, "진행 중인 행사가 없습니다. 등록데스크에 문의해 주세요.");
				}
			}
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			log.error("현장등록 QR 조회 실패", e);
			return fail(response, "QR 조회 중 오류가 발생했습니다.");
		}
	}

	private static ResponseEntity<Map<String, Object>> fail(Map<String, Object> response, String msg) {
		response.put("result", "F");
		response.put("msg", msg);
		return ResponseEntity.ok(response);
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
