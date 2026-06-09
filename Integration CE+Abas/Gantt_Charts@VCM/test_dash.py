import dash
from dash import dcc, html, Input, Output
import plotly.express as px
import pandas as pd

# Sample DataFrame with links
df = pd.DataFrame({
    "x": [1, 2, 3],
    "y": [10, 20, 30],
    "label": ["A", "B", "C"],
    "url": [
        "https://example.com/a",
        "https://example.com/b",
        "https://example.com/c"
    ]
})

# Create Plotly Express figure with custom hover
fig = px.scatter(
    df,
    x="x",
    y="y",
    hover_name="label",
    custom_data=["url"]
)

# Custom hovertemplate to show link visually
fig.update_traces(
    hovertemplate=(
        "<b>%{hovertext}</b><br>" +
        "Link: %{customdata[0]}<extra></extra>"
    )
)

# Initialize Dash app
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

if __name__ == "__main__":
    app.run(debug=True)
