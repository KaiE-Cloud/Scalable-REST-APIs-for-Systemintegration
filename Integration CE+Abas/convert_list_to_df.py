import pandas as pd
from datetime import datetime, timedelta




# Input list
'''
task_list = [
    ('1. Analyse und Anforderung', 20), ('1.1 Kick-Off-Meeting durchführen', 2), ('1.2 Ist-Analyse durchführen', 5), ('1.3 Risikoanalyse', 2), ('1.4 Sollkonzept erstellen', 5), ('1.5 Erstellung und Abnahme des Pflichtenhefts', 6), ('2. Projektplanung und Entwurf', 10), ('2.1 Auswahl Vorgehensmodell', 1), ('2.2 Definition Arbeitspakete', 1), ('2.3 Erstellung GANTT-Diagramm', 1), ('2.4 Ressourcen- und Kostenplan', 2), ('2.5 Erstellung QM-Plan', 1), ('2.6 Entwurfsdokumente (ERD, UML)', 2), ('2.7 Erstellung Testfall-Katalog', 2), ('3. Entwicklung und Implementierung', 40), ('3.1 Anfragen neuer Orders und Acknowledgement', 4), ('3.2 Mapping der Parameter auf Abas', 4), ('3.3 Import in Abas', 6), ('3.4 Feedback zur Sendungsverfolgung', 4), ('3.5 Exception- und Error Handling (Verbindungsebene)', 3), ('3.6 Protokollierung', 3), ('3.7 Aufruf und Steuerung', 4), ('3.8 Code-Review', 3), ('3.9 Bugfixing', 5), ('3.10 Programmdokumentation', 4), ('4. Abschluss', 10), ('4.1 Erstellen QM-Bericht', 2), ('4.2 Durchführung Soll-Ist-Vergleich', 2), ('4.3 Projektdokumentation', 3), ('4.4 Projektabnahme', 3)
]
'''
task_list="""1. Analyse und Anforderung (20h)
1.1 Kick-Off-Meeting durchführen (2h)
1.2 Ist-Analyse durchführen (5h)
1.3 Risikoanalyse (2h)
1.4 Sollkonzept erstellen (5h)
1.5 Erstellung und Abnahme des Pflichtenhefts (6h)
2. Projektplanung und Entwurf (10h)
2.1 Auswahl Vorgehensmodell (1h)
2.2 Definition Arbeitspakete (1h)
2.3 Erstellung GANTT-Diagramm (1h)
2.4 Ressourcen- und Kostenplan (2h)
2.5 Erstellung QM-Plan (1h)
2.6 Entwurfsdokumente (ERD, UML) (2h)
2.7 Erstellung Testfall-Katalog (2h)
3. Entwicklung und Implementierung (40h)
3.1 Anfragen neuer Orders und Acknowledgement (4h)
3.2 Mapping der Parameter auf Abas (4h)
3.3 Import in Abas (6h)
3.4 Feedback zur Sendungsverfolgung (4h)
3.5 Exception- und Error Handling (Verbindungsebene) (3h)
3.6 Protokollierung (3h)
3.7 Aufruf und Steuerung (4h)
3.8 Code-Review (3h)
3.9 Bugfixing (5h)
3.10 Programmdokumentation (4h)
4. Abschluss (10h)
4.1 Erstellen QM-Bericht (2h)
4.2 Durchführung Soll-Ist-Vergleich (2h)
4.3 Projektdokumentation (3h)
4.4 Projektabnahme (3h)"""

tasks = []
ws_indices = []
h_values = []

def list_lines(wbs_str, tasks, ws_indices):
    newline_index = 0
    for x in range(0, len(wbs_str)):
        if wbs_str[x] == "\n":
            tasks.append(wbs_str[newline_index:x].strip())
            line = wbs_str[newline_index:x]
            for i in range(len(line) - 1, -1, -1):
                if line[i].isspace():
                    ws_indices.append(i)
                    break
            newline_index = x + 1
    if newline_index < len(wbs_str):
        tasks.append(wbs_str[newline_index:].strip())
    if newline_index < len(wbs_str):
        line = wbs_str[newline_index:]
        for i in range(len(line) - 1, -1, -1):
            if line[i].isspace():
                ws_indices.append(i)
                break
    return tasks, ws_indices

def reformat_list(tasks, ws_indices, h_values):
    for y in range(0, len(tasks)):
        try:
            h_values.append(int(tasks[y][ws_indices[y]+2:tasks[y].find("h", ws_indices[y], len(tasks[y])-1)]))
        except ValueError:
            h_values.append(float(tasks[y][ws_indices[y]+2:tasks[y].find("h", ws_indices[y], len(tasks[y])-1)]))
    for y in range(0, len(tasks)):
        tasks[y] = tasks[y][:ws_indices[y]]
    for y in range(0, len(tasks)):
        tasks[y] = (tasks[y], h_values[y])
    return tasks

tasks, ws_indices = list_lines(task_list, tasks, ws_indices)
task_list = reformat_list(tasks, ws_indices, h_values)




# Today's date
start_date = datetime.now()
data = []

for task, duration in task_list:
    finish_date = start_date + timedelta(hours=duration)
    data.append({
        "Task": task,
        "Start": start_date.strftime("%Y-%m-%d %H:%M"),
        "Finish": finish_date.strftime("%Y-%m-%d %H:%M")
    })
    # Update start date for the next task to the finish date of the current task
    start_date = finish_date

# Create DataFrame
df = pd.DataFrame(data)