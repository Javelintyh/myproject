package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiResponse;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/qr")
public class QrController {

    @GetMapping(value = "/png")
    public ResponseEntity<byte[]> png(@RequestParam String payload,
                                      @RequestParam(defaultValue = "240") int size) throws WriterException, IOException {
        byte[] png = generatePng(payload, size);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        return new ResponseEntity<>(png, headers, HttpStatus.OK);
    }

    @GetMapping(value = "/base64")
    public ResponseEntity<ApiResponse<?>> base64(@RequestParam String payload,
                                                 @RequestParam(defaultValue = "240") int size) throws WriterException, IOException {
        byte[] png = generatePng(payload, size);
        String b64 = Base64.getEncoder().encodeToString(png);
        Map<String, Object> data = new HashMap<>();
        data.put("imageBase64", b64);
        data.put("dataUri", "data:image/png;base64," + b64);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    private byte[] generatePng(String payload, int size) throws WriterException, IOException {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, StandardCharsets.UTF_8.name());
        BitMatrix matrix = new MultiFormatWriter().encode(payload, BarcodeFormat.QR_CODE, size, size, hints);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", baos);
        return baos.toByteArray();
    }
}













