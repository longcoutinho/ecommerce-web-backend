package com.example.demo.services.report;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.util.Collections;

@Service
public class GoogleSheetService {
    public static void main(String[] args) {
        // Đường dẫn đến file credentials.json
        String credentialsPath = "path/to/credentials.json";

        try {
            // Lấy thông tin xác thực từ file credentials.json
            GoogleCredentials credentials = GoogleCredentials.fromStream(new FileInputStream(credentialsPath))
                    .createScoped(Collections.singletonList(SheetsScopes.SPREADSHEETS));

            // Khởi tạo HttpTransport
            HttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();

            // Khởi tạo GsonFactory
            GsonFactory jsonFactory = GsonFactory.getDefaultInstance();

            // Khởi tạo Sheets API client
            Sheets sheetsService = new Sheets.Builder(httpTransport, jsonFactory, new HttpCredentialsAdapter(credentials))
                    .setApplicationName("Your Application Name")
                    .build();

            // Tiếp tục thực hiện các tác vụ với Sheets API
            // ...
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
