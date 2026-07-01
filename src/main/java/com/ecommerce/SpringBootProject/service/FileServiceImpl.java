package com.ecommerce.SpringBootProject.service;


import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServiceImpl implements  FileService{

    @Override
    public String uploadImage(String path, MultipartFile file) throws IOException {
        String originalfilename = file.getOriginalFilename();
        String randomId = UUID.randomUUID().toString();
        String filename = randomId.concat(originalfilename.substring(originalfilename.lastIndexOf('.')));
        String filepath = path + File.separator+filename;
        File folder = new File(path);
        if(!folder.exists()){
            folder.mkdir();
        }
        Files.copy(file.getInputStream(), Paths.get(filepath));
        return filename;
    }

}
