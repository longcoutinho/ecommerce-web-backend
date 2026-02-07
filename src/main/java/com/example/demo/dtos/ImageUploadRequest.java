package com.example.demo.dtos;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ImageUploadRequest {
    private Long index;
    private MultipartFile image;
}