package com.example;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class Main {

    private static final String XML_FILE = "restaurant.xml";
    private static final String XSD_FILE = "restaurant.xsd";

    public static void main(String[] args) {
        Main processor = new Main();

        System.out.println("VALIDATION XML/XSD");
        System.out.println("-------------------------------------------------------");
        processor.validateXMLWithXSD();

        // Étape 2: Interrogation XPath
        System.out.println("\n\nINTERROGATION XPATH");

        processor.executeXPathQueries();

        System.out.println("Traitement terminé avec succès!");
    }
    public void validateXMLWithXSD() {
        try {
            InputStream xmlStream = getClass().getClassLoader().getResourceAsStream(XML_FILE);
            InputStream xsdStream = getClass().getClassLoader().getResourceAsStream(XSD_FILE);
            
            if (xmlStream == null || xsdStream == null) {
                System.err.println("✗ ERREUR: Fichiers XML ou XSD introuvables dans resources/");
                return;
            }
            
            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            
            Schema schema = schemaFactory.newSchema(new StreamSource(xsdStream));
            
            Validator validator = schema.newValidator();
            validator.validate(new StreamSource(xmlStream));
            
            System.out.println("VALIDATION RÉUSSIE");
            System.out.println("  Le fichier XML est conforme au schéma XSD.");
            System.out.println("  Fichier XML: " + XML_FILE);
            System.out.println("  Fichier XSD: " + XSD_FILE);
            
        } catch (SAXException e) {
            System.err.println("ERREUR DE VALIDATION:");
            System.err.println("  Le document XML n'est pas conforme au schéma XSD.");
            System.err.println("  Détails: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("ERREUR D'ENTRÉE/SORTIE:");
            System.err.println("  Impossible de lire les fichiers XML ou XSD.");
            System.err.println("  Détails: " + e.getMessage());
        }
    }


    public void executeXPathQueries() {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            
            InputStream xmlStream = getClass().getClassLoader().getResourceAsStream(XML_FILE);
            
            if (xmlStream == null) {
                System.err.println("ERREUR: Fichier XML introuvable dans resources/");
                return;
            }
            
            Document document = builder.parse(xmlStream);
            
            XPathFactory xPathFactory = XPathFactory.newInstance();
            XPath xpath = xPathFactory.newXPath();

            System.out.println("Document XML chargé avec succès.\n");

            // Requête 1:
            executeQuery(xpath, document, 
                "Tous les noms de plats du menu",
                "//plat/nom/text()");

            // Requête 2:
            executeQuery(xpath, document,
                "Plats en promotion",
                "//plat[@enPromotion='true']/nom/text()");

            // Requête 3:
            executeQueryWithConcatenation(xpath, document,
                "Clients fidèles (noms complets)",
                "//client[@fidele='true']", "prenom", "nom");

            // Requête 4:
            executeQuery(xpath, document,
                "Plats végétariens",
                "//plat[vegetarien='true']/nom/text()");

            // Requête 5:
            executeQueryWithCalories(xpath, document,
                " Plats avec moins de 700 calories",
                "//plat[calories < 700]");

            // Requête 6:
            executeQueryWithPoints(xpath, document,
                "Clients avec plus de 300 points de fidélité",
                "//client[pointsFidelite > 300]");

            // Requête 7: 
            executeQuery(xpath, document,
                "IDs des commandes livrées à domicile",
                "//commande[typeLivraison='domicile']/@id");

            // Requête 8:
            executeCountQuery(xpath, document,
                "Nombre total de plats au menu",
                "count(//plat)");

            // Requête 9:
            executeNumberQuery(xpath, document,
                "Prix moyen des plats (en TND)",
                "sum(//plat/prix) div count(//plat)");

            // Requête 10:
            executeQueryWithPoste(xpath, document,
                " Employés à temps plein",
                "//employe[horaire='temps_plein']");

            // Requête 11:
            executeQuery(xpath, document,
                "Commandes avec montant total > 40 TND",
                "//commande[montantTotal > 40]/@id");

            // Requête 12:
            executeQuery(xpath, document,
                "Plats de catégorie 'Plat Tunisien'",
                "//plat[categorie='Plat Tunisien']/nom/text()");

            // Requête 13:
            executeQueryWithConcatenation(xpath, document,
                "Clients habitant à Tunis",
                "//client[adresse/ville='Tunis']", "prenom", "nom");

            // Requête 14:
            executeQuery(xpath, document,
                "Commandes en cours",
                "//commande[@statut='en_préparation' or @statut='en_livraison']/@id");

            // Requête 15:
            executeNumberQuery(xpath, document,
                "Masse salariale totale (en TND)",
                "sum(//employe/salaire)");

        } catch (ParserConfigurationException e) {
            System.err.println("ERREUR DE CONFIGURATION:");
            System.err.println("  " + e.getMessage());
        } catch (SAXException e) {
            System.err.println("ERREUR DE PARSING:");
            System.err.println("  " + e.getMessage());
        } catch (IOException e) {
            System.err.println("ERREUR D'ENTRÉE/SORTIE:");
            System.err.println("  " + e.getMessage());
        }
    }

    private void executeQuery(XPath xpath, Document document, String description, String expression) {
        try {
            System.out.println("\n" + description);
            System.out.println("Résultats:");
            
            XPathExpression xPathExpression = xpath.compile(expression);
            Object result = xPathExpression.evaluate(document, XPathConstants.NODESET);
            
            NodeList nodes = (NodeList) result;
            
            if (nodes.getLength() == 0) {
                System.out.println("  (Aucun résultat trouvé)");
            } else {
                for (int i = 0; i < nodes.getLength(); i++) {
                    String value = nodes.item(i).getNodeValue();
                    if (value == null) {
                        value = nodes.item(i).getTextContent();
                    }
                    System.out.println("  - " + value);
                }
                System.out.println("  Total: " + nodes.getLength() + " résultat(s)");
            }
            
        } catch (XPathExpressionException e) {
            System.err.println("Erreur dans l'expression XPath: " + e.getMessage());
        }
    }

    private void executeCountQuery(XPath xpath, Document document, String description, String expression) {
        try {
            System.out.println("\n" + description);
            
            XPathExpression xPathExpression = xpath.compile(expression);
            Double result = (Double) xPathExpression.evaluate(document, XPathConstants.NUMBER);
            
            System.out.println("Résultat: " + result.intValue());
            
        } catch (XPathExpressionException e) {
            System.err.println("Erreur dans l'expression XPath: " + e.getMessage());
        }
    }

    private void executeNumberQuery(XPath xpath, Document document, String description, String expression) {
        try {
            System.out.println("\n" + description);
            
            XPathExpression xPathExpression = xpath.compile(expression);
            Double result = (Double) xPathExpression.evaluate(document, XPathConstants.NUMBER);
            
            System.out.println("Résultat: " + String.format("%.2f", result));
            
        } catch (XPathExpressionException e) {
            System.err.println("Erreur dans l'expression XPath: " + e.getMessage());
        }
    }

    private void executeQueryWithConcatenation(XPath xpath, Document document, String description, 
                                               String baseExpression, String field1, String field2) {
        try {
            System.out.println("\n" + description);
            System.out.println("Résultats:");
            
            XPathExpression xPathExpression = xpath.compile(baseExpression);
            NodeList nodes = (NodeList) xPathExpression.evaluate(document, XPathConstants.NODESET);
            
            if (nodes.getLength() == 0) {
                System.out.println("  (Aucun résultat trouvé)");
            } else {
                for (int i = 0; i < nodes.getLength(); i++) {
                    org.w3c.dom.Node node = nodes.item(i);
                    
                    String value1 = xpath.evaluate(field1, node);
                    String value2 = xpath.evaluate(field2, node);
                    
                    System.out.println("  - " + value1 + " " + value2);
                }
                System.out.println("  Total: " + nodes.getLength() + " résultat(s)");
            }
            
        } catch (XPathExpressionException e) {
            System.err.println("Erreur dans l'expression XPath: " + e.getMessage());
        }
    }

    private void executeQueryWithCalories(XPath xpath, Document document, String description, String expression) {
        try {
            System.out.println("\n" + description);
            System.out.println("Résultats:");
            
            XPathExpression xPathExpression = xpath.compile(expression);
            NodeList nodes = (NodeList) xPathExpression.evaluate(document, XPathConstants.NODESET);
            
            if (nodes.getLength() == 0) {
                System.out.println("  (Aucun résultat trouvé)");
            } else {
                for (int i = 0; i < nodes.getLength(); i++) {
                    org.w3c.dom.Node node = nodes.item(i);
                    
                    String nom = xpath.evaluate("nom", node);
                    String calories = xpath.evaluate("calories", node);
                    
                    System.out.println("  - " + nom + " (" + calories + " cal)");
                }
                System.out.println("  Total: " + nodes.getLength() + " résultat(s)");
            }
            
        } catch (XPathExpressionException e) {
            System.err.println("Erreur dans l'expression XPath: " + e.getMessage());
        }
    }

    private void executeQueryWithPoints(XPath xpath, Document document, String description, String expression) {
        try {
            System.out.println("\n" + description);
            System.out.println("Résultats:");
            
            XPathExpression xPathExpression = xpath.compile(expression);
            NodeList nodes = (NodeList) xPathExpression.evaluate(document, XPathConstants.NODESET);
            
            if (nodes.getLength() == 0) {
                System.out.println("  (Aucun résultat trouvé)");
            } else {
                for (int i = 0; i < nodes.getLength(); i++) {
                    org.w3c.dom.Node node = nodes.item(i);
                    
                    String prenom = xpath.evaluate("prenom", node);
                    String nom = xpath.evaluate("nom", node);
                    String points = xpath.evaluate("pointsFidelite", node);
                    
                    System.out.println("  - " + prenom + " " + nom + " - " + points + " pts");
                }
                System.out.println("  Total: " + nodes.getLength() + " résultat(s)");
            }
            
        } catch (XPathExpressionException e) {
            System.err.println("Erreur dans l'expression XPath: " + e.getMessage());
        }
    }
    private void executeQueryWithPoste(XPath xpath, Document document, String description, String expression) {
        try {
            System.out.println("\n" + description);
            System.out.println("Résultats:");
            
            XPathExpression xPathExpression = xpath.compile(expression);
            NodeList nodes = (NodeList) xPathExpression.evaluate(document, XPathConstants.NODESET);
            
            if (nodes.getLength() == 0) {
                System.out.println("  (Aucun résultat trouvé)");
            } else {
                for (int i = 0; i < nodes.getLength(); i++) {
                    org.w3c.dom.Node node = nodes.item(i);
                    
                    String prenom = xpath.evaluate("prenom", node);
                    String nom = xpath.evaluate("nom", node);
                    String poste = xpath.evaluate("@poste", node);
                    
                    System.out.println("  - " + prenom + " " + nom + " - " + poste);
                }
                System.out.println("  Total: " + nodes.getLength() + " résultat(s)");
            }
            
        } catch (XPathExpressionException e) {
            System.err.println("Erreur dans l'expression XPath: " + e.getMessage());
        }
    }
}