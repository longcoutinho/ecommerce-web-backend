package com.example.demo.services.tables;

import com.example.demo.repositories.tables.FileRepositoryJPA;
import com.example.demo.repositories.tables.entities.FileEntity;
import com.example.demo.utils.enums.ErrorApp;
import com.example.demo.utils.exception.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;


import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServiceJPA {
    @Autowired
    FileRepositoryJPA fileRepositoryJPA;

    public FileEntity saveFile(MultipartFile file, Long productId) throws IOException {
        if (file == null) throw new CustomException(ErrorApp.FILE_NOT_EXIST);
        String pathStr = System.getProperty("user.home") + File.separator + "images" + File.separator + productId.toString();
        Path path = Paths.get(pathStr);
        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
            File textFile = new File(pathStr, file.getOriginalFilename());
            FileOutputStream outputStream = new FileOutputStream(textFile);
            outputStream.write(file.getBytes());
            FileEntity fileEntity = new FileEntity();
            fileEntity.setPath(textFile.getPath());
            fileEntity.setName(file.getName());
            fileEntity = fileRepositoryJPA.save(fileEntity);
            fileEntity.setUrl("/image/" + fileEntity.getId());
            return fileRepositoryJPA.save(fileEntity);
        }
        catch (Exception e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    public FileEntity saveHomePageFile(MultipartFile file, UUID fileId) throws IOException {
        if (file == null) throw new CustomException(ErrorApp.FILE_NOT_EXIST);
        String pathStr = System.getProperty("user.home") + File.separator + "images" + File.separator + "homepage" +  File.separator + fileId.toString();
        Path path = Paths.get(pathStr);
        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
            File textFile = new File(pathStr, file.getOriginalFilename());
            FileOutputStream outputStream = new FileOutputStream(textFile);
            outputStream.write(file.getBytes());
            FileEntity fileEntity = new FileEntity();
            fileEntity.setPath(textFile.getPath());
            fileEntity.setName(file.getName());
            fileEntity = fileRepositoryJPA.save(fileEntity);
            fileEntity.setUrl("/image/" + fileEntity.getId());
            return fileRepositoryJPA.save(fileEntity);
        }
        catch (Exception e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    public byte[] getByteFileById(Long id) throws IOException {
        FileEntity file = fileRepositoryJPA.findById(id).get();
        byte[] array = Files.readAllBytes(Paths.get(file.getPath()));
        return array;
    }

    public FileEntity findById(Long imageId) {
        if (fileRepositoryJPA.findById(imageId).isEmpty()) return null;
        return fileRepositoryJPA.findById(imageId).get();
    }
}
