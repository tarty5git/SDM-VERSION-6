package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import java.io.InputStream;

public interface DocumentHandler {
    boolean supports(String extension);
    void parse(InputStream is, Document document) throws Exception;
}
