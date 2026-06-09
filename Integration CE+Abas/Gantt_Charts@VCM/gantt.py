# -*- coding: utf-8 -*-

import os
import sys
import math
import plotly.express as px
import plotly.graph_objs as go
import pandas as pd
from datetime import datetime, timedelta

import dash
from dash import dcc, html, Input, Output
import os
from flask import send_from_directory




# Input

#print("\n\n")
#print()
#title = input("Projekttitel:                              ")
#print()
'''
check = False
while check == False:
    start_date = input("Startdatum nach Format (YYYY-MM-DD HH:MM): ")
    print()
    try:
        start_date = datetime.strptime(start_date, "%Y-%m-%d %H:%M")
        check = True
    except ValueError:
        print("! time data does not match format")
        print()
'''
start_date = datetime.now()
with open(os.path.realpath(sys.argv[0]).replace("gantt.py", "task_list.txt"), "r", encoding='utf-8') as file:     # gantt.py
    task_list = file.read()
print("\n\n")
print("Arbeitspakete:")
print()
print(task_list)
print("\n\n")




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
        tasks[y] = tasks[y][:ws_indices[y]]
        tasks[y] = (tasks[y], h_values[y])
    return tasks




tasks, ws_indices = list_lines(task_list, tasks, ws_indices)
task_list = reformat_list(tasks, ws_indices, h_values)




data = []
y=0
#duration_total=0
#sub_duration_total=0

start=start_date.strftime("%Y-%m-%d")

for task, duration in task_list:

    reset=False
    for i in range(0, len(task_list[y][0])):
        if task_list[y][0][i].isspace():
            if i==2:
                reset=True
                break




    duration = ((duration / 8) * 16) + duration

    finish_date = start_date + timedelta(hours=duration)




    start_task=start_date.strftime("%Y-%m-%d")
    end_task=finish_date.strftime("%Y-%m-%d")

    task_range = pd.date_range(start=start_task, end=end_task, freq="D")

    if any(task_range.dayofweek >= 5):
        finish_date = finish_date + timedelta(hours=48)
    else:
        pass

    '''
    if reset==True:
        duration_total = duration_total + duration
        if duration_total > 120:
            duration = ((duration_total // 120) * 48) + duration
            duration_total = duration_total - 120
        else:
            pass
    else:
        sub_duration_total = sub_duration_total + duration
        if sub_duration_total > 120:
            duration = ((sub_duration_total // 120) * 48) + duration
            sub_duration_total = sub_duration_total - 120
        else:
            pass
    '''




    if reset==True:
        category = task_list[y][0][3:ws_indices[y]]

    data.append({
        "Task": task,
        "Start": start_date.strftime("%Y-%m-%d %H:%M"),
        "Finish": finish_date.strftime("%Y-%m-%d %H:%M"),
        "Category": category,
        #"url": "https://www.gfn.de/"
        "file": "flow_Fehlerbehandlung Imports_.pdf"
    })

    if reset==True:
        pass
    else:
        start_date = finish_date

    y=y+1

end=finish_date.strftime("%Y-%m-%d")



'''
for x in range(1, 30):
    data.append({
        "file": "Folie_" + str(x) + ".pdf"
    })
'''




df = pd.DataFrame(data)

df["file"] = "/files/" + df["file"]

date_range = pd.date_range(start=start, end=end, freq="D")

weekend_shapes = []
curr_date = pd.to_datetime(start).date()
end_date = pd.to_datetime(end).date()

while curr_date <= end_date:
    if curr_date.weekday() >= 5:
        weekend_shapes.append(dict(
            type="rect",
            xref="x",
            yref="paper",
            x0=curr_date,
            x1=curr_date + timedelta(days=1),
            y0=0,
            y1=1,
            fillcolor="rgba(200, 200, 200, 0.3)",
            line=dict(width=0),
            layer="below"
        ))
    curr_date += timedelta(days=1)




'''
phase_shapes = []

for row in data:
    if "Category" in row and row["Category"]:  # Assumes phases have a non-empty 'Category'
        start_phase = pd.to_datetime(row["Start"])
        end_phase = pd.to_datetime(row["Finish"])
        phase_shapes.append(dict(
            type="rect",
            xref="x",
            yref="y",
            x0=start_phase,
            x1=end_phase,
            y0=row["Task"],
            y1=row["Task"],
            line=dict(width=0),
            fillcolor="rgba(255, 255, 255, 0.2)",  # Light overlay
            layer="above"
        ))

        # Add diagonal line pattern using annotations or slanted lines
        num_lines = 10  # adjust for more/less diagonal lines
        total_seconds = (end_phase - start_phase).total_seconds()
        step = total_seconds / num_lines

        for i in range(num_lines):
            line_start = start_phase + timedelta(seconds=i * step)
            line_end = line_start + timedelta(hours=1)  # Slant span

            phase_shapes.append(dict(
                type="line",
                xref="x",
                yref="y",
                x0=line_start,
                x1=line_end,
                y0=row["Task"],
                y1=row["Task"],
                line=dict(color="white", width=1, dash="dot"),
                layer="above"
            ))
'''




fig = px.timeline(
    df, 
    x_start="Start",
    x_end="Finish",
    y="Task",
    color="Category", #color="Completion_pct"
    hover_name="Task",
    hover_data=["Start", "Finish"],
    title="Schnittstellenanwendung im REST Paradigma - den Medienbruch als SFTP-Server umgehen", #"Gantt-Diagramm: Integration ABAS ↔ ChannelEngine"
    template="plotly_white",
    #custom_data=["Category", "Start", "Finish", "url"]
    custom_data=["file"]
)

fig.update_yaxes(autorange="reversed")

fig.update_layout(
    xaxis_title="Time",
    yaxis_title="Task",
    title_font_size=20,
    xaxis=dict(tickmode='array', tickvals=date_range, tickformat="%a %b %d"),
    margin=dict(l=0, r=0, t=50, b=50),
    hoverlabel=dict(bgcolor="white", font_size=12, font_family="Arial"),
    font=dict(family="Verdana", size=16, color="white"),
    shapes=weekend_shapes
    #shapes=weekend_shapes + phase_shapes
)

fig.update_traces(
    marker=dict(line=dict(width=1, color="black"), opacity=0.8),
    hovertemplate=("<b>%{hovertext}</b><br>" + "Folie: %{customdata[0]}<extra></extra>")
)

#fig.show()




'''
app = dash.Dash(__name__)

app.layout = html.Div([
    dcc.Graph(id="plot", figure=fig),
    dcc.Location(id="url", refresh=True)  # handles redirection
])

@app.callback(
    Output("url", "href"),
    Input("plot", "clickData")
)
def open_link(clickData):
    if clickData:
        return clickData["points"][0]["customdata"][0]
    return dash.no_update
'''

# Dash app
app = dash.Dash(__name__)
server = app.server  # Flask server

# Layout
app.layout = html.Div([
    dcc.Graph(id="plot", figure=fig, style={"height": "100vh", "width": "100%"}),
    dcc.Store(id="clicked-url"),
    html.Div(id="dummy")
])

# Route to serve files
@server.route("/files/<path:filename>")
def serve_file(filename):
    return send_from_directory("files", filename)

# Store clicked file path
@app.callback(
    Output("clicked-url", "data"),
    Input("plot", "clickData")
)
def store_click_url(clickData):
    if clickData:
        return clickData["points"][0]["customdata"][0]
    return dash.no_update

# Client-side: open in new tab
app.clientside_callback(
    """
    function(url) {
        if (url) {
            window.open(url, '_blank');
        }
        return '';
    }
    """,
    Output("dummy", "children"),
    Input("clicked-url", "data")
)

app.run(debug=True)




input("Press Enter to exit")