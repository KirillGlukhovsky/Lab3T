package furniture;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class XmlFile {
    public static List<FurnitureSet> read(String path) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File(path));
        NodeList nodes = doc.getElementsByTagName("furnitureSet");
        List<FurnitureSet> result = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            String[] fields = {
                    e.getAttribute("id"),
                    text(e, "type"),
                    text(e, "model"),
                    text(e, "material"),
                    text(e, "piecesCount"),
                    text(e, "price"),
                    text(e, "releaseDate")
            };
            try {
                result.add(Validator.parseFields(fields));
            } catch (IllegalArgumentException ex) {
                ErrorLog.write("XML: элемент №" + (i + 1) + " пропущен (" + ex.getMessage() + ")");
            }
        }
        return result;
    }

    public static void write(String path, Collection<FurnitureSet> items) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element root = doc.createElement("furnitureSets");
        doc.appendChild(root);
        for (FurnitureSet s : items) {
            Element e = doc.createElement("furnitureSet");
            e.setAttribute("id", String.valueOf(s.getId()));
            addChild(doc, e, "type", s.getType());
            addChild(doc, e, "model", s.getModel());
            addChild(doc, e, "material", s.getMaterial());
            addChild(doc, e, "piecesCount", String.valueOf(s.getPiecesCount()));
            addChild(doc, e, "price", String.valueOf(s.getPrice()));
            addChild(doc, e, "releaseDate", Validator.formatDate(s.getReleaseDate()));
            root.appendChild(e);
        }
        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.transform(new DOMSource(doc), new StreamResult(new File(path)));
    }

    private static String text(Element parent, String name) {
        NodeList list = parent.getElementsByTagName(name);
        return list.getLength() == 0 ? "" : list.item(0).getTextContent();
    }

    private static void addChild(Document doc, Element parent, String name, String value) {
        Element child = doc.createElement(name);
        child.setTextContent(value);
        parent.appendChild(child);
    }
}
