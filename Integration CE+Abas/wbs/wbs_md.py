# -*- coding: utf-8 -*-

wbs_dict = {
    "1. Analyse und Anforderung": {
        "1.1 Kick-Off-Meeting durchführen": [
        ],
        "1.2 Ist-Analyse durchführen": [
        ],
        "1.3 Risikoanalyse": [
        ],
        "1.4 Sollkonzept erstellen": [
        ],
        "1.5 Erstellung und Abnahme des Pflichtenhefts": [
        ]
    },
    "2. Projektplanung und Entwurf": {
        "2.1 Auswahl Vorgehensmodell": [
        ],
        "2.2 Definition Arbeitspakete als Markdown": [
        ],
        "2.3 Work Breakdown Structure": [
        ],
        "2.4 Erstellung GANTT-Diagramm": [
        ],
        "2.5 Ressourcen- und Kostenplan": [
        ],
        "2.6 Erstellung QM-Plan": [
        ],
        "2.7 Erstellung Testfall-Katalog": [
        ]
    },
    "3. Entwicklung und Implementierung": {
        "3.1 GET/POST Requests neuer Orders und Acknowledgement": [
        ],
        "3.2 Mapping und Import der Flussdaten in das ERP-System": [
        ],
        "3.3 Feedback zur Versandinformation und Sendungsverfolgung": [
        ],
        "3.4 Exception- und Error Handling": [
        ],
        "3.5 Protokollierung": [
        ],
        "3.6 Aufruf und Steuerung": [
        ],
        "3.7 Verschlüsselung": [
        ],
        "3.8 Code-Review und Fehlerbehebung": [
        ]
    },
    "4. Abschluss": {
        "4.1 Erstellen QM-Bericht": [
        ],
        "4.2 Durchführung Soll-Ist-Vergleich": [
        ],
        "4.3 Projektabnahme": [
        ]
    },
    "5. Anhang": {
        "5.1 Softwaredokumentation": [
        ]
    }
}

def print_ascii_wbs(wbs_dict):
    def recurse_wbs(subtree, prefix="", is_last=True):
        for idx, (key, value) in enumerate(subtree.items()):
            is_last_entry = idx == len(subtree) - 1
            connector = "└── " if is_last_entry else "├── "
            print(prefix + connector + key)

            # Prepare next level's prefix
            next_prefix = prefix + ("    " if is_last_entry else "│   ")

            if isinstance(value, dict):
                recurse_wbs(value, next_prefix, is_last_entry)
            elif isinstance(value, list):
                for i, item in enumerate(value):
                    item_connector = "└── " if i == len(value) - 1 else "├── "
                    print(next_prefix + item_connector + item)

    print("Markdown – Integration ABAS ↔ ChannelEngine\n")
    recurse_wbs(wbs_dict)

# Ausgabe in Konsole
print_ascii_wbs(wbs_dict)

# Optional: auch in Datei schreiben
with open("wbs_ascii.txt", "w", encoding="utf-8") as f:
    import sys
    original_stdout = sys.stdout
    sys.stdout = f
    print_ascii_wbs(wbs_dict)
    sys.stdout = original_stdout