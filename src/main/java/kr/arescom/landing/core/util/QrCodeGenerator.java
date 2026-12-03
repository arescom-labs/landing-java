package kr.arescom.landing.core.util;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Component;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

/**
 * QR 이미지 생성 (기존 LandingQR MainController 와 같은 크기·색)
 */
@Component
public class QrCodeGenerator {

	private static final int SIZE = 200;
	private static final int QR_COLOR = 0xff140d05;
	private static final int BG_COLOR = 0xfffafafc;

	/** 내용을 QR PNG 로 만들어 Base64 문자열로 돌려준다. */
	public String toBase64Png(String content) {
		try {
			BitMatrix bitMatrix = new QRCodeWriter().encode(
					content, BarcodeFormat.QR_CODE, SIZE, SIZE,
					Map.of(EncodeHintType.MARGIN, 1));

			BufferedImage image = MatrixToImageWriter.toBufferedImage(
					bitMatrix, new MatrixToImageConfig(QR_COLOR, BG_COLOR));

			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ImageIO.write(image, "PNG", baos);
			return Base64.getEncoder().encodeToString(baos.toByteArray());
		} catch (WriterException | IOException e) {
			throw new IllegalStateException("QR 생성 실패", e);
		}
	}
}
