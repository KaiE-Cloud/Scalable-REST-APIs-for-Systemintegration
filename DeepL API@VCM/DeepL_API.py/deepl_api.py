# -*- coding: utf-8 -*-

import os
import sys
import requests

from datetime import datetime
from openpyxl import load_workbook




DEEPL_API_KEY = 'ef0fdcd6-8b67-15ce-c854-b4104ddeedb4' ## necessary api key provided by deepl. choose from the list in deepl-account. ask supervisor for permission if uncertain. check https://www.deepl.com/en/your-account/keys
# MAX_TEXT_LENGTH = 5000                               ## a limit of characters for parameter 'text' in 'translations' by deepl. apparently 1.5k - 2k. not clear
# RATE_LIMIT = 120                                     ## requests per min. not necessary




print("\n\n\n\n")
source_lang = input("Source Language ISO: ")
print()
target_lang = input("Target Language ISO: ")
print("\n\n\n\n")




def translate(texts, source_lang, target_lang, rows, columns, custom_filename, fileNames):
    logs_active = False
    closed = False
    while closed == False:
        url = "https://api.deepl.com/v2/translate"
        params = {
            'auth_key': DEEPL_API_KEY,
            'text': texts,
            'source_lang': source_lang,
            'target_lang': target_lang
        }
        try:
            response = requests.post(url, data=params)
            if int(str(response.status_code)[:1]) == 3:
                custom_tmp_dir_3 = os.path.realpath(sys.argv[0]).replace("deepl_api.py", "logs\\3 – Redirection\\")
                custom_filepath = os.path.join(custom_tmp_dir_3, custom_filename)
                os.makedirs(custom_tmp_dir_3, exist_ok=True)
                with open(custom_filepath, "a", encoding='utf-8') as tmp_file:
                    try:
                        tmp_file.write("Final URL:", str(response.url))
                    except ValueError as e:
                        tmp_file.write("Value error on response:", str(e))
                    try:
                        tmp_file.write("Redirect history:", str(response.history))
                    except ValueError as e:
                        tmp_file.write("Value error on response:", str(e))
                    '''
                    tmp_file.write("\n\n")
                    tmp_file.write("Untranslated Cells (row, column): ")
                    tmp_file.write("\n")
                    for g in range(len(texts)):
                        if g != len(texts) - 1:
                            tmp_file.write(str(rows[g]) + ", " + str(columns[g]) + "; ")
                        else:
                            tmp_file.write(str(rows[g]) + ", " + str(columns[g]))
                    tmp_file.write("\n\n\n\n\n")
                    '''
                logs_active = True
            elif int(str(response.status_code)[:1]) == 4:
                if response.json()["message"] == "Value for 'source_lang' not supported." or response.json()["message"] == "Value for 'target_lang' not supported.":
                    pass
                elif response.json()["message"] == "Quota Exceeded":
                    print("\n\n\n\n")
                    print("Character usage quota exceeded. Please check https://www.deepl.com/en/your-account/usage")
                    print()
                    input("Press Enter to exit")
                    sys.exit()
                else:
                    custom_tmp_dir_4 = os.path.realpath(sys.argv[0]).replace("deepl_api.py", "logs\\4 – Client error\\")
                    custom_filepath = os.path.join(custom_tmp_dir_4, custom_filename)
                    os.makedirs(custom_tmp_dir_4, exist_ok=True)
                    with open(custom_filepath, "a", encoding='utf-8') as tmp_file:
                        tmp_file.write(str(response.json()))
                        tmp_file.write("\n\n")
                        tmp_file.write("Untranslated Cells (row, column): ")
                        tmp_file.write("\n")
                        for g in range(len(texts)):
                            if g != len(texts) - 1:
                                tmp_file.write(str(rows[g]) + ", " + str(columns[g]) + "; ")
                            else:
                                tmp_file.write(str(rows[g]) + ", " + str(columns[g]))
                        tmp_file.write("\n\n\n\n\n")
                    logs_active = True
            elif int(str(response.status_code)[:1]) == 5:
                custom_tmp_dir_5 = os.path.realpath(sys.argv[0]).replace("deepl_api.py", "logs\\5 – Server error\\")
                custom_filepath = os.path.join(custom_tmp_dir_5, custom_filename)
                os.makedirs(custom_tmp_dir_5, exist_ok=True)
                with open(custom_filepath, "a", encoding='utf-8') as tmp_file:
                    try:
                        tmp_file.write(str(response.json()))
                    except ValueError:
                        try:
                            tmp_file.write(str(response.text))
                        except ValueError as e:
                            tmp_file.write("Value error on response:", str(e))
                    tmp_file.write("\n\n")
                    tmp_file.write("Untranslated Cells (row, column): ")
                    tmp_file.write("\n")
                    for g in range(len(texts)):
                        if g != len(texts) - 1:
                            tmp_file.write(str(rows[g]) + ", " + str(columns[g]) + "; ")
                        else:
                            tmp_file.write(str(rows[g]) + ", " + str(columns[g]))
                    tmp_file.write("\n\n\n\n\n")
                logs_active = True
            response.raise_for_status()
            result = response.json()
            closed = True
            return result, source_lang, target_lang, logs_active, custom_filename
        except requests.RequestException as e:
            if response.json()["message"] == "Value for 'source_lang' not supported.":
                print()
                source_lang = input("! Die Quellsprache wird nicht unterstützt. Source Language ISO: ")
            elif response.json()["message"] == "Value for 'target_lang' not supported.":
                print()
                sequence = len(target_lang)
                target_lang = input("! Die Zielsprache wird nicht unterstützt.  Target Language ISO: ")
                custom_filename = custom_filename[0:len(fileNames[i][:-5])+1] + target_lang.upper() + custom_filename[len(fileNames[i][:-5])+1+sequence:]
            else:
                print()
                print(f"Fehler bei der API-Anfrage: {e}")
                #print(response.json()) ########## ########## ########## ##########
                closed = True
                return texts, source_lang, target_lang, logs_active, custom_filename
        except KeyError:
            print()
            print("Fehler beim Verarbeiten der API-Antwort")
            #print(response.json()) ########## ########## ########## ##########
            closed = True
            return texts, source_lang, target_lang, logs_active, custom_filename

def get_fileNames():
    closed = False
    while closed == False:
        try:
            directory = os.path.realpath(sys.argv[0]).replace("deepl_api.py", "inputs.xlsx\\")
            closed = True
        except PermissionError:
            print("\n")
            print("! Permission Error: Kann nicht übersetzt werden, weil mindestens ein Input geöffnet ist")
            input("                    Schließe die Excel Datei(en) und drücke Enter zum wiederholen")
        except FileNotFoundError:
            print("\n")
            print("! Path Error: Verzeichnispfad oder Dateipfade unstimmig")
            input('              Bitte starte die Anwendung erneut. Enter zum beenden')
            sys.exit()
    fileNames = []
    for name in os.listdir(directory):
        closed = False
        while closed == False:
            try:
                with open(os.path.join(directory, name)) as f:
                    fileNames.append(name)
                closed = True
            except PermissionError:
                print("\n")
                print("! Permission Error: Kann nicht übersetzt werden, weil mindestens ein Input geöffnet ist")
                input("                    Schließe die Excel Datei(en) und drücke Enter zum wiederholen")
            except FileNotFoundError:
                print("\n")
                print("! Path Error: Verzeichnispfad oder Dateipfade unstimmig")
                input('              Bitte starte die Anwendung erneut. Enter zum beenden')
                sys.exit()
    return fileNames




fileNames = get_fileNames()




for i in range(len(fileNames)):
    closed = False
    while closed == False:
        try:
            wb = load_workbook(os.path.realpath(sys.argv[0]).replace("deepl_api.py", "inputs.xlsx\\" + fileNames[i]), data_only=True)
            closed = True
        except PermissionError:
            print("\n")
            print("! Permission Error: Kann nicht übersetzt werden, weil mindestens ein Input geöffnet ist")
            input("                    Schließe die Excel Datei(en) und drücke Enter zum wiederholen")
        except FileNotFoundError:
            print("\n")
            print("! Path Error: Verzeichnispfad oder Dateipfade unstimmig")
            input('              Bitte starte die Anwendung erneut. Enter zum beenden')
            sys.exit()

    ws = wb.active

    sheet = wb.worksheets[0]
    row_count = sheet.max_row
    column_count = sheet.max_column

    print("File: " + fileNames[i])
    custom_filename = fileNames[i][:-5] + "_" + target_lang.upper() + "_" + str(datetime.today()).replace(':', ';')[0:19] + ".tmp"
    texts = []
    rows = []
    columns = []
    z = 0
    for x in range(1, column_count+1):
        for y in range(2, row_count+1):
            if isinstance(ws.cell(row=y, column=x).value, int) == True or isinstance(ws.cell(row=y, column=x).value, float) == True or ws.cell(row=y, column=x).value == None:
                if y == row_count and x == column_count:
                    pass
                else:
                    continue
            else:
                texts.append(ws.cell(row=y, column=x).value)
                rows.append(y)
                columns.append(x)
                z=z+1
            if z % 50 == 0 and z != 0:
                translations, source_lang, target_lang, logs_active, custom_filename = translate(texts, source_lang, target_lang, rows, columns, custom_filename, fileNames)
                print("\n\n\n\n")
                print(len(texts))
                for t in range(50):
                    print(str(rows[t]) + ", " + str(columns[t]) + ", " + texts[t])
                    try:
                        print(str(rows[t]) + ", " + str(columns[t]) + ", " + translations['translations'][t]['text'])
                        ws.cell(row=rows[t], column=columns[t]).value = translations['translations'][t]['text']
                    except:
                        print
                texts = []
                rows = []
                columns= []
            elif y == row_count and x == column_count:
                translations, source_lang, target_lang, logs_active, custom_filename = translate(texts, source_lang, target_lang, rows, columns, custom_filename, fileNames)
                print("\n\n\n\n")
                print(len(texts))
                for t in range(len(texts)):
                    print(str(rows[t]) + ", " + str(columns[t]) + ", " + texts[t])
                    try:
                        print(str(rows[t]) + ", " + str(columns[t]) + ", " + translations['translations'][t]['text'])
                        ws.cell(row=rows[t], column=columns[t]).value = translations['translations'][t]['text']
                    except:
                        print
                texts = []
                rows = []
                columns= []

    print("\n\n")

    closed = False
    while closed == False:
        try:
            wb.save(os.path.realpath(sys.argv[0]).replace("deepl_api.py", "translations.csv\\") + fileNames[i][:-5] + "_" + target_lang.upper() + ".csv")
            closed = True
        except PermissionError:
            print("\n")
            print("! Permission Error: Kann nicht übersetzt werden, weil mindestens ein Input geöffnet ist")
            input("                    Schließe die Excel Datei(en) und drücke Enter zum wiederholen")
        except FileNotFoundError:
            print("\n")
            print("! Path Error: Verzeichnispfad oder Dateipfade unstimmig")
            input('              Bitte starte die Anwendung erneut. Enter zum beenden')
            sys.exit()

print("\n")
print("All files translated")

if logs_active == True:
    print()
    print("! Errors detected: check folder 'logs' for details")
else:
    print()
    print("No errors")

print()
input("Press Enter to exit")
sys.exit()