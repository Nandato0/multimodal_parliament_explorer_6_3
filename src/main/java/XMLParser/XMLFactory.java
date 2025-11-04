package XMLParser;

import XMI.XMIParser;
import org.eclipse.jetty.xml.XmlParser;

/**
 * factory für XML
 * @author ziad
 */
public class XMLFactory {
    CheckReden checkReden = new CheckReden();
    RedenDownlaod redenDownlaod = new RedenDownlaod();
    XMLParserMDB  xmlParserMDB= new XMLParserMDB();
    XMlParserReden xmlParserReden = new XMlParserReden();

}
