from pathlib import Path
from xml.sax.saxutils import escape
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet
from reportlab.graphics.shapes import Drawing, Rect, String, Line, Polygon, PolyLine
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, PageBreak, Image

ROOT = Path(__file__).resolve().parents[1]
styles = getSampleStyleSheet()
navy = colors.HexColor("#18334e")
blue = colors.HexColor("#deebf7")
styles["Title"].textColor = navy
styles["Heading2"].textColor = navy
story = []

def heading(title):
    story.append(Paragraph(title, styles["Heading2"]))

def paragraph(text):
    story.append(Paragraph(escape(text), styles["BodyText"]))
    story.append(Spacer(1, 7))

def box(drawing, x, y, width, label):
    drawing.add(Rect(x, y, width, 29, rx=5, ry=5, fillColor=blue, strokeColor=navy))
    drawing.add(String(x + width / 2, y + 10, label, textAnchor="middle", fontSize=9, fillColor=navy))

def arrow(drawing, x, y, end_x, end_y):
    import math
    drawing.add(Line(x, y, end_x, end_y, strokeColor=navy))
    angle = math.atan2(end_y - y, end_x - x)
    points = [end_x, end_y]
    for offset in (-0.5, 0.5):
        points += [end_x - 7 * math.cos(angle + offset), end_y - 7 * math.sin(angle + offset)]
    drawing.add(Polygon(points, fillColor=navy, strokeColor=None))

def architecture():
    d = Drawing(450, 237)
    for x, y, width, label in [
        (165, 202, 120, "Angular"), (165, 157, 120, "Gateway WebFlux"),
        (0, 108, 125, "Beneficiary Service"), (163, 108, 125, "Transfer Service"),
        (325, 108, 125, "Chat Bot Service"), (0, 45, 125, "H2 bénéficiaires"),
        (163, 45, 125, "H2 virements"), (325, 45, 125, "Axon Server"),
    ]:
        box(d, x, y, width, label)
    for x in (63, 225, 387):
        arrow(d, 225, 157, x, 137)
    arrow(d, 225, 202, 225, 186)
    arrow(d, 63, 108, 63, 74)
    arrow(d, 225, 108, 225, 74)
    d.add(PolyLine([(102, 108), (102, 32), (387, 32)], strokeColor=navy, fillColor=None))
    arrow(d, 387, 32, 387, 45)
    arrow(d, 255, 108, 350, 74)
    arrow(d, 325, 125, 288, 125)
    d.add(PolyLine([(387, 108), (387, 94), (63, 94)], strokeColor=navy, fillColor=None))
    arrow(d, 63, 94, 63, 108)
    d.add(String(297, 129, "MCP", fontSize=7, fillColor=navy))
    d.add(String(0, 17, "Eureka : enregistrement et découverte des services", fontSize=10))
    d.add(String(0, 2, "Config Server : configuration centralisée", fontSize=10))
    return d

def classes():
    d = Drawing(450, 150)
    for x, y, width, label in [
        (0, 115, 123, "BankController"), (163, 115, 135, "LedgerAggregate"),
        (327, 115, 123, "Événements métier"), (0, 53, 123, "McpController"),
        (163, 53, 135, "ReadEntry / View"), (327, 53, 123, "Projection"),
        (163, 0, 135, "ReadRepository")
    ]:
        box(d, x, y, width, label)
    for coords in [(123,129,163,129),(298,129,327,129),(385,115,385,82),
                   (327,67,298,67),(229,53,229,29),(123,58,163,21),(65,115,163,76)]:
        arrow(d, *coords)
    return d

story.append(Paragraph("Systèmes distribués agentiques", styles["Title"]))
paragraph("Houdaifa Bahou • ENSET • POC de gestion des bénéficiaires et des virements")
heading("Q1. Préparation et rendu")
paragraph("Réacteur Maven multi-module. Le code, les commandes de démonstration et le pipeline accompagnent ce rapport. Le dépôt Git local est nommé bahou-houdaifa-examen-sd-enset. Le suivi de la publication, du Google Sheet et du dépôt Classroom est indiqué dans le bilan.")
heading("Q2. Architecture technique")
story.append(architecture())
paragraph("Les requêtes du navigateur passent par la Gateway. Les commandes métier produisent des événements stockés dans Axon Server. Chaque projection applique ces événements et alimente sa propre base H2. Les outils MCP consultent les projections.")
story.append(PageBreak())
heading("Q2. Diagramme de classes global")
story.append(classes())
domain = Drawing(450, 120)
for x, name, details in [
    (0, "Bénéficiaire", ["id, nom, prénom", "RIB, PersonType", "PHYSICAL | LEGAL"]),
    (234, "Virement", ["id, beneficiaryId, RIB débité", "montant, description, date", "TransferType, Status"])
]:
    domain.add(Rect(x, 20, 216, 83, rx=5, ry=5, fillColor=blue, strokeColor=navy))
    domain.add(String(x + 10, 86, name, fontName="Helvetica-Bold", fontSize=10))
    domain.add(Line(x, 78, x + 216, 78, strokeColor=navy))
    for index, detail in enumerate(details):
        domain.add(String(x + 10, 65 - 14 * index, detail, fontName="Helvetica", fontSize=9))
arrow(domain, 234, 77, 216, 77)
domain.add(String(234, 7, "Un bénéficiaire peut recevoir plusieurs virements", fontSize=8, textAnchor="middle"))
story.append(domain)
paragraph("Le schéma s'applique aux deux services métier. En lecture, McpController et BankController consultent ReadRepository. Un virement référence le bénéficiaire par son identifiant. Les deux services possèdent leurs propres agrégats, événements et modèles de lecture.")
heading("Q3. Bénéficiaires")
paragraph("La création vérifie le nom, le prénom, le type et les 24 chiffres du RIB dans une méthode privée. Created alimente le modèle de lecture. La consultation est disponible via GET /api/beneficiaries et via l'outil MCP list_beneficiaries.")
heading("Q4. Virements")
paragraph("Un montant supérieur à 100 DH est exigé. Une méthode privée simule un solde disponible de 10 000 DH. La création produit Created et place le virement dans PENDING. Depuis PENDING, les transitions EXECUTED, REJECTED et CANCELED sont autorisées. Ces états sont terminaux. Updated permet de reconstruire l'état et de mettre à jour la projection.")
heading("Q5. Assistant")
paragraph("Les deux services métier proposent des outils MCP de lecture. Le chatbot initialise les échanges JSON-RPC, appelle les outils et présente les résultats. Un fournisseur de modèle peut être activé par configuration. Le mode local permet de démontrer les deux appels avec des données fictives.")
heading("Q6 et Q7. Infrastructure et interface")
paragraph("Eureka assure la découverte, Spring Cloud Config fournit les paramètres et la Gateway WebFlux route vers les noms Eureka. L'interface Angular permet de créer et lister les bénéficiaires et virements, de changer l'état d'un virement et de consulter l'assistant.")
story.append(PageBreak())
heading("Q8. Livraison et intégration continue")
paragraph("Le Dockerfile Java construit le module demandé. Le frontend est construit puis servi par Nginx. Docker Compose monte des volumes pour les événements et les deux H2. GitHub Actions prévoit la compilation, les tests et un déploiement de démonstration lançable manuellement.")
heading("Q9. Sécurité proposée")
paragraph("Utiliser un fournisseur OIDC et le flux Authorization Code avec PKCE. Contrôler la signature du JWT, l'émetteur, le destinataire et l'expiration à la Gateway et dans les services métier. Vérifier le propriétaire de chaque bénéficiaire et virement, limiter les mises à jour d'état selon le rôle, et appliquer la même portée de lecture aux outils MCP.")
paragraph("Protéger les échanges externes par TLS et les échanges internes par mTLS. Isoler Eureka, Config, Axon et MCP sur un réseau privé. Stocker les secrets dans un gestionnaire, masquer les RIB dans les journaux et tracer les changements d'état. Limiter la transmission de données au modèle aux champs autorisés et nécessaires.")
heading("Bilan des vérifications")
evidence = ROOT / "evidence"
for line in (evidence / "results.txt").read_text(encoding="utf-8").splitlines():
    if line:
        paragraph(line)
for image in sorted(evidence.glob("*.png")):
    story.append(PageBreak())
    heading("Résultat de test — " + image.stem)
    figure = Image(str(image))
    scale = min(440 / figure.imageWidth, 620 / figure.imageHeight)
    figure.drawWidth = figure.imageWidth * scale
    figure.drawHeight = figure.imageHeight * scale
    story.append(figure)

def footer(canvas, document):
    canvas.setFont("Helvetica", 8)
    canvas.setFillColor(navy)
    canvas.drawString(72, 39, "ENSET | POC bancaire")
    canvas.drawRightString(523, 39, str(document.page))

SimpleDocTemplate(str(ROOT / "rapport.pdf"), title="Examen Systèmes Distribués Agentiques",
                  author="Houdaifa Bahou").build(story, onFirstPage=footer, onLaterPages=footer)
