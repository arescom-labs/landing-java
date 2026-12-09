package kr.arescom.landing.onsite.adhrnc.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import kr.arescom.landing.onsite.adhrnc.vo.OnsiteAdhrncVO;

/**
 * 현장등록 (TB_ADHRNC_MANAGE)
 *
 * 기존 LandingQR MainDAO_SQL.xml 이관.
 * 행사는 기존과 같이 TB_EVENT_MANAGE 에서 USE_AT = 'Y' 인 현재 행사를 쓴다.
 */
@Mapper
public interface OnsiteAdhrncMapper {

	/** 현재 행사가 있는지 (없으면 null) */
	@Select("""
		SELECT EVENT_ID
		FROM TB_EVENT_MANAGE
		WHERE USE_AT = 'Y'
		LIMIT 1
		""")
	Integer selectActiveEventId();

	/** 현재 행사에서 같은 휴대폰 번호로 등록된 건수 (하이픈 유무 무시) */
	@Select("""
		SELECT COUNT(*)
		FROM TB_ADHRNC_MANAGE
		WHERE EVENT_ID = #{eventId}
		AND REPLACE(MOBLPHON, '-', '') = #{moblphon}
		AND USE_AT = 'Y'
		""")
	int selectCountByPhone(@Param("eventId") Integer eventId, @Param("moblphon") String moblphon);

	/** 현재 행사에서 같은 이메일로 등록된 건수 (scanKey=email, 앞뒤 공백·대소문자 무시) */
	@Select("""
		SELECT COUNT(*)
		FROM TB_ADHRNC_MANAGE
		WHERE EVENT_ID = #{eventId}
		AND LOWER(TRIM(EMAIL)) = LOWER(#{email})
		AND USE_AT = 'Y'
		""")
	int selectCountByEmail(@Param("eventId") Integer eventId, @Param("email") String email);

	/** 현재 행사에서 성함 + 이메일로 참가자 조회 (scanKey=email, QR 다시 보기) */
	@Select("""
		SELECT
			ADHRNC_NO
			, EVENT_ID
			, ADHRNC_NM
			, MOBLPHON
			, EMAIL
			, BRCD_DATA
		FROM TB_ADHRNC_MANAGE
		WHERE EVENT_ID = #{eventId}
		AND LOWER(TRIM(EMAIL)) = LOWER(#{email})
		AND REPLACE(ADHRNC_NM, ' ', '') = REPLACE(#{adhrncNm}, ' ', '')
		AND USE_AT = 'Y'
		ORDER BY ADHRNC_NO DESC
		LIMIT 1
		""")
	OnsiteAdhrncVO selectByNameAndEmail(
			@Param("eventId") Integer eventId,
			@Param("adhrncNm") String adhrncNm,
			@Param("email") String email);

	/**
	 * 현재 행사에서 성함 + 휴대폰 번호로 참가자 조회 (QR 다시 보기)
	 * - 휴대폰 하이픈, 성함 공백은 무시하고 비교
	 */
	@Select("""
		SELECT
			ADHRNC_NO
			, EVENT_ID
			, ADHRNC_NM
			, MOBLPHON
			, EMAIL
			, BRCD_DATA
		FROM TB_ADHRNC_MANAGE
		WHERE EVENT_ID = #{eventId}
		AND REPLACE(MOBLPHON, '-', '') = #{moblphon}
		AND REPLACE(ADHRNC_NM, ' ', '') = REPLACE(#{adhrncNm}, ' ', '')
		AND USE_AT = 'Y'
		ORDER BY ADHRNC_NO DESC
		LIMIT 1
		""")
	OnsiteAdhrncVO selectByNameAndPhone(
			@Param("eventId") Integer eventId,
			@Param("adhrncNm") String adhrncNm,
			@Param("moblphon") String moblphon);

	/**
	 * 현장등록 저장
	 * - REGIST_SE 1001(현장), PARTCPT_SE 1001(참석자)
	 * - 안내번호 GDL_NO: 현장등록 중 최대값 + 1, 2001부터
	 * - JRXML_TYPE: 행사 설정값, 없으면 roll_base
	 * - REGIST_PC: 기존과 같이 등록 일시(yyyyMMddHHmmss)
	 */
	@Insert("""
		INSERT INTO TB_ADHRNC_MANAGE (
			EVENT_ID
			, REGIST_SE
			, PARTCPT_SE
			, ADHRNC_NM
			, POSIT
			, DEPT
			, CLSF
			, MOBLPHON
			, BRCD_DATA
			, EMAIL
			, NATION
			, GDL_NO
			, JRXML_TYPE
			, EXT1
			, EXT2
			, EXT3
			, EXT4
			, EXT5
			, RM
			, REGIST_PC
			, USE_AT
		)
		SELECT
			E.EVENT_ID
			, '1001'
			, '1001'
			, #{adhrncNm}
			, #{posit}
			, #{dept}
			, #{clsf}
			, #{moblphon}
			, #{brcdData}
			, #{email}
			, #{nation}
			, COALESCE(H.NEW_GDL_NO, 2001)
			, CASE
				WHEN E.JRXML_TYPE IS NULL OR E.JRXML_TYPE = '' THEN 'roll_base'
				ELSE E.JRXML_TYPE
			  END
			, #{ext1}
			, #{ext2}
			, #{ext3}
			, #{ext4}
			, #{ext5}
			, #{rm}
			, DATE_FORMAT(NOW(), '%Y%m%d%H%i%s')
			, 'Y'
		FROM TB_EVENT_MANAGE E
		LEFT JOIN (
			SELECT
				EVENT_ID
				, CASE
					WHEN MAX(GDL_NO) IS NULL THEN 2001
					WHEN MAX(GDL_NO) < 2000 THEN 2001
					ELSE MAX(GDL_NO) + 1
				  END AS NEW_GDL_NO
			FROM TB_ADHRNC_MANAGE
			WHERE REGIST_SE = '1001'
			AND EVENT_ID = #{eventId}
			GROUP BY EVENT_ID
		) H ON E.EVENT_ID = H.EVENT_ID
		WHERE E.EVENT_ID = #{eventId}
		""")
	int insertOnsite(OnsiteAdhrncVO vo);
}
