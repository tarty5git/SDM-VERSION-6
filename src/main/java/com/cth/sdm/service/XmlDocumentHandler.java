package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import com.cth.sdm.model.DocumentSection;
import org.springframework.stereotype.Component;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.StringWriter;

@Component
public class XmlDocumentHandler implements DocumentHandler {

    @Override
    public boolean supports(String extension) {
        return "xml".equalsIgnoreCase(extension);
    }

    @Override
    public void parse(InputStream is, Document document) throws Exception {
        byte[] bytes = is.readAllBytes();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();

        org.w3c.dom.Document xmlDoc;
        try {
            xmlDoc = builder.parse(new ByteArrayInputStream(bytes));
        } catch (Exception e) {
            // If XML parsing fails, treat it as general XML text
            String txt = new String(bytes);
            DocumentSection sec = new DocumentSection("Raw XML Data", txt, 1);
            document.addSection(sec);
            return;
        }

        Element root = xmlDoc.getDocumentElement();
        String rootName = root.getNodeName();

        // Convert the full xml to a pretty-printed text section
        String prettyXml = formatXml(root);
        DocumentSection mainSec = new DocumentSection("Root Element: " + rootName, prettyXml, 1);
        document.addSection(mainSec);

        // Also segment by child elements for detailed view sections
        NodeList children = root.getChildNodes();
        int displayOrder = 2;
        int maxSections = 10; // Keep a sensible limit
        for (int i = 0; i < children.getLength() && displayOrder <= maxSections; i++) {
            Node node = children.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                String elName = node.getNodeName();
                String elContent = formatXml((Element) node);
                DocumentSection subSec = new DocumentSection("Element Section: " + elName, elContent, displayOrder++);
                document.addSection(subSec);
            }
        }
    }

    private String formatXml(Element el) {
        try {
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");

            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(el), new StreamResult(writer));
            return writer.toString().trim();
        } catch (Exception e) {
            return el.getTextContent();
        }
    }
}
