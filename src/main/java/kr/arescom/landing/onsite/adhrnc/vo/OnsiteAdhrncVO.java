package kr.arescom.landing.onsite.adhrnc.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 현장등록 참가자 (arescom DB TB_ADHRNC_MANAGE)
 *
 * 기존 LandingQR(JSP) AdvanceAdhrncVO 중 현장등록에서 쓰는 항목만 둔다.
 */
@Getter
@Setter
public class OnsiteAdhrncVO {
	private Integer adhrncNo;
	private Integer eventId;

	private String adhrncNm;   // 성함
	private String posit;      // 소속
	private String dept;       // 부서
	private String clsf;       // 직함
	private String moblphon;   // 휴대폰(숫자만)
	private String email;      // 이메일
	private String nation;     // 국적 (NATION)
	private String brcdData;   // QR 내용 (scanKey에 따라 휴대폰 번호 또는 이메일)

	private String ext1;       // 행사별 추가 항목 (unboxday: 웨비나 참석 여부)
	private String ext2;       // (unboxday: 참여 경로)
	private String ext3;
	private String ext4;
	private String ext5;
	private String rm;
}
