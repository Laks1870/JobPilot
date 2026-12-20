package com.example.jobpilot.util;

import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;

@Component
public class TextExtractor {

    public  String extract(InputStream in) throws IOException, TikaException, SAXException {

        BodyContentHandler handler = new BodyContentHandler(-1);
        new AutoDetectParser().parse(in, handler, new Metadata(), new ParseContext());
        return handler.toString();
    }
}