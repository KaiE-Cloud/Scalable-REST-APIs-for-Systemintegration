# -*- coding: utf-8 -*-

from graphviz import Digraph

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

def build_vertical_wbs_graph(wbs_dict):
    dot = Digraph(comment="WBS – Integration ABAS ↔ ChannelEngine")
    dot.attr(rankdir="LR", size="40")  # Layout: Left to Right (tree flows horizontally)

    from itertools import count
    counter = count(0)

    # Add a root node (optional)
    root_id = f"node{next(counter)}"
    dot.node(root_id, "WBS – Integration ABAS ↔ ChannelEngine", shape="ellipse", style="filled", fillcolor="#c8e6c9")

    top_level_ids = []

    def add_nodes(dot, parent_id, subtree, counter):
        for key, value in subtree.items():
            node_id = f"node{next(counter)}"
            dot.node(node_id, key, shape="box", style="filled", fillcolor="#e1f5fe")
            if parent_id:
                dot.edge(parent_id, node_id)
            else:
                top_level_ids.append(node_id)  # Track top-level nodes

            if isinstance(value, dict):
                add_nodes(dot, node_id, value, counter)
            elif isinstance(value, list):
                for item in value:
                    leaf_id = f"node{next(counter)}"
                    dot.node(leaf_id, item, shape="note", style="filled", fillcolor="#fff9c4")
                    dot.edge(node_id, leaf_id)

    add_nodes(dot, root_id, wbs_dict, counter)

    # Force top-level nodes to be aligned in the same rank (horizontal row)
    with dot.subgraph() as s:
        s.attr(rank='same')
        for node_id in top_level_ids:
            s.node(node_id)

    return dot

# Build and render
wbs_graph_vertical = build_vertical_wbs_graph(wbs_dict)
wbs_graph_vertical.render('wbs_tree', format='png', cleanup=False)