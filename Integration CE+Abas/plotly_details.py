import pandas as pd
import plotly.express as px
from datetime import datetime, timedelta

# Sample Data
data = [
    {"Task": "Job A", "Start": "2025-05-14 08:00", "Finish": "2025-05-14 12:00", "Category": "Planning", "Resource": "Team 1"},
    {"Task": "Job B", "Start": "2025-05-14 12:30", "Finish": "2025-05-14 16:30", "Category": "Execution", "Resource": "Team 2"},
    {"Task": "Job C", "Start": "2025-05-15 08:00", "Finish": "2025-05-15 10:00", "Category": "Testing", "Resource": "Team 1"},
]

# Convert to DataFrame
df = pd.DataFrame(data)

# Convert date strings to datetime objects
df["Start"] = pd.to_datetime(df["Start"])
df["Finish"] = pd.to_datetime(df["Finish"])

# Create a Gantt chart with enhanced details
fig = px.timeline(
    df,
    x_start="Start",
    x_end="Finish",
    y="Task",
    color="Category",        # Color by category for better distinction
    hover_name="Task",       # Show task name on hover
    hover_data=["Resource", "Start", "Finish"],  # Additional hover data
    title="Enhanced Project Timeline",
    template="plotly_dark"   # Apply dark theme for better contrast
)

# Update layout for better visual clarity
fig.update_layout(
    xaxis_title="Time",
    yaxis_title="Task",
    title_font_size=20,
    xaxis=dict(tickformat="%Y-%m-%d %H:%M"),
    margin=dict(l=0, r=0, t=50, b=50),
    hoverlabel=dict(bgcolor="white", font_size=12, font_family="Arial"),
)

# Update traces for bar height and opacity
fig.update_traces(marker=dict(line=dict(width=1, color="black"), opacity=0.8))

fig.show()
