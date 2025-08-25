package com.shgny.word2pdf.controller;

import com.shgny.word2pdf.dto.Result;
import com.shgny.word2pdf.utils.Word2PDFConverter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/word2pdf")
public class Word2PDFController {
    @PostMapping
    public Result convertWordToPdf(@RequestParam("file") MultipartFile file) {
        try {
            // 生成临时文件路径
            String originalFilename = file.getOriginalFilename();
            String tempFilePath = System.getProperty("java.io.tmpdir") + File.separator + UUID.randomUUID() + "_" + originalFilename;
            file.transferTo(new File(tempFilePath));
            // 生成输出PDF文件路径
            String outputFilePath = System.getProperty("java.io.tmpdir") + File.separator + UUID.randomUUID() + ".pdf";
            // 执行转换
            Word2PDFConverter.convert(tempFilePath, outputFilePath);
            // 返回下载链接或者处理逻辑
            return Result.ok(outputFilePath);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.fail("文件处理失败: " + e.getMessage());
        }
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadPdf(@RequestParam("file") String fileName) {
        String filePath = System.getProperty("java.io.tmpdir") + File.separator + fileName;
        File file = new File(filePath);
        if (!file.exists()) {
            return ResponseEntity.status(404).body(null);
        }
        try {
            byte[] bytes = java.nio.file.Files.readAllBytes(file.toPath());
            return ResponseEntity.ok()
                    .contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                    .header("Content-Disposition", "attachment; filename=\"" + fileName + "\"")
                    .body(bytes);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(null);
        }
    }
}
