# -*- coding: utf-8 -*-

import os
import sys
import csv
import time
import shutil
import requests
from configobj import ConfigObj
from pathlib import Path
from datetime import datetime

from requests_toolbelt.utils import dump




## iterate and list folder
def list_folder():
    directory = Path(read_config('directories', 'sendungsnummern'))
    pulls = []
    for csv_file in directory.iterdir():
        if csv_file.is_file() and csv_file.suffix.lower() == '.csv':
            pulls.append(csv_file.name)
    ## check for files
    if pulls == []:
        print()
        print()
        print()
        print()
        print("Keine Sendungsnummern erfasst")
        print()
        print()
        print()
        print()
        sys.exit()
    return pulls

## read csv
def read_csv(file_name):
    filename = read_config('directories', 'sendungsnummern') + file_name
    rows = []
    with open(filename, 'r', newline='', encoding='utf-8') as csvfile:
        csvreader = csv.reader(csvfile)
        for row in csvreader:
            rows.append(row)
    linesTotal = 0
    for row in rows:
        linesTotal=linesTotal+1
    w, h = 1, linesTotal
    lines = [[0 for linesTotal in range(w)] for y in range(h)]
    y=0
    for row in rows:
        for col in row:
            lines[y][0] = ("%10s" % col)
        y=y+1
    return lines

## update csv
def update_csv(file_name, row_index, col_index, value, first_found):
    if row_index == 0 and col_index == 1:
        filename = read_config('directories', 'sendungsnummern') + file_name
        first_found = False
    elif first_found == True:
        filename = read_config('directories', 'sendungsnummern') + file_name
        first_found = False
    else:
        filename = read_config('directories', 'status') + file_name
    with open(filename, 'r', newline='', encoding='utf-8') as csvfile:
        reader = list(csv.reader(csvfile, delimiter=';'))
    while len(reader[row_index]) <= col_index:
        reader[row_index].append("")
    reader[row_index][col_index] = value
    output = read_config('directories', 'status') + file_name
    with open(output, 'w', newline='', encoding='utf-8') as csvfile:
        writer = csv.writer(csvfile, delimiter=';')
        writer.writerows(reader)
    return first_found

## read config
def read_config(section, key):
    config = ConfigObj(os.path.realpath(sys.argv[0]).replace("dhl_tracking.py", "config.ini"))
    config[section] = config.get(section, {})
    value = config[section][key]
    return value




host = read_config('DHL_REST', 'host')
apikey = read_config('DHL_REST', 'apikey')

headers = {
    "DHL-API-Key": apikey,
    "Accept": "application/json"
}

pulls = list_folder()

logs_timestamp_1 = datetime.today().strftime('%d.%m.%Y')
logs_timestamp_2 = datetime.now().strftime("%H:%M:%S").replace(':', ';')[0:5]




print()
for x in range(len(pulls)):
    sendungsnummern = read_csv(pulls[x])
    print()
    print()
    print()
    print("File: " + pulls[x])
    print()
    y = 0
    count_clienterror = 0
    count_servererror = 0
    notFound_consecutive = 0
    check_notFound = False
    clienterror_tolerance = int(read_config("request_handling", "retries_throttle"))
    servererror_tolerance = int(read_config("request_handling", "retries_server"))
    first_found = True
    while y < (len(sendungsnummern)):
        retries = int(read_config('request_handling', 'retries_connection'))
        timeout = float(read_config('request_handling', 'timeout_request')), float(read_config('request_handling', 'timeout_response'))
        attempts = []
        for attempt in range(1, retries + 1):
            try:
                if check_notFound == False:
                    response = requests.get(host + '?trackingNumber=' + sendungsnummern[y][0].split(';')[1], headers=headers, timeout=timeout)
                else:
                    response = requests.get(host + '?trackingNumber=' + leading_zero, headers=headers, timeout=timeout)
                break
            except (requests.ConnectionError, requests.Timeout) as e:
                print(f"! Attempt {attempt} failed on Status: \n" + str({e}))
                print()
                attempts.append("Attempt " + str(attempt) + ":\n")
                attempts.append(str({e}) + "\n\n")
                if attempt < retries:
                    time.sleep(1)
                else:
                    print("! All attempts failed")
                    parent_directory_1 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "Connection and Timeouts"
                    folder_path_1 = parent_directory_1 / logs_timestamp_1
                    folder_path_1.mkdir(parents=True, exist_ok=True)
                    parent_directory_2 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "Connection and Timeouts" / logs_timestamp_1
                    folder_path_2 = parent_directory_2 / logs_timestamp_2
                    folder_path_2.mkdir(parents=True, exist_ok=True)
                    custom_tmp_dir_6 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "Connection and Timeouts" / logs_timestamp_1 / logs_timestamp_2
                    custom_filename = "failed_connection_or_timeout.tmp"
                    custom_filepath = Path(os.path.join(custom_tmp_dir_6, custom_filename))
                    os.makedirs(custom_tmp_dir_6, exist_ok=True)
                    with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                        for i in range(0, len(attempts), 2):
                            tmp_file.write(str(attempts[i]))
                            tmp_file.write(str(attempts[i+1]))
                    source_dir = read_config('directories', 'sendungsnummern')
                    destination_dir = read_config('directories', 'archiv')
                    if x != 0:
                        print()
                        print()
                        print()
                        print()
                    for i in range(x):
                        csv_file = pulls[i]
                        source_path = os.path.join(source_dir, csv_file)
                        destination_path = os.path.join(destination_dir, csv_file)
                        shutil.move(source_path, destination_path)
                        print(f'Moved: {csv_file}')
                    print()
                    print()
                    print()
                    print()
                    sys.exit() ## ##
            except (requests.exceptions.MissingSchema, requests.exceptions.InvalidURL) as e:
                print(f"! Invalid or missing URL (host) on Status: \n" + str({e}))
                parent_directory_1 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "Invalid or missing URL (host)"
                folder_path_1 = parent_directory_1 / logs_timestamp_1
                folder_path_1.mkdir(parents=True, exist_ok=True)
                parent_directory_2 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "Invalid or missing URL (host)" / logs_timestamp_1
                folder_path_2 = parent_directory_2 / logs_timestamp_2
                folder_path_2.mkdir(parents=True, exist_ok=True)
                custom_tmp_dir_7 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "Invalid or missing URL (host)" / logs_timestamp_1 / logs_timestamp_2
                custom_filename = "invalid_or_missing_URL(host).tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_7, custom_filename))
                os.makedirs(custom_tmp_dir_7, exist_ok=True)
                with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                    tmp_file.write(str({e}))
                source_dir = read_config('directories', 'sendungsnummern')
                destination_dir = read_config('directories', 'archiv')
                if x != 0:
                    print()
                    print()
                    print()
                    print()
                for i in range(x):
                    csv_file = pulls[i]
                    source_path = os.path.join(source_dir, csv_file)
                    destination_path = os.path.join(destination_dir, csv_file)
                    shutil.move(source_path, destination_path)
                    print(f'Moved: {csv_file}')
                print()
                print()
                print()
                print()
                sys.exit() ## ##

        print(str(response.status_code))
        print()
        
        if int(str(response.status_code)[:1]) == 3:
            parent_directory_1 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "3 – Redirection"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "3 – Redirection" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_3 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "3 – Redirection" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = sendungsnummern[y][0].split(';')[1]
            custom_filepath = Path(os.path.join(custom_tmp_dir_3, custom_filename))
            os.makedirs(custom_tmp_dir_3, exist_ok=True)
            index=1
            while custom_filepath.exists():
                custom_filename = sendungsnummern[y][0].split(';')[1] + "_" + str(index) + ".tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_3, custom_filename))
                os.makedirs(custom_tmp_dir_3, exist_ok=True)
                index+=1
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
        elif int(str(response.status_code)[:1]) == 4:
            parent_directory_1 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "4 – Client error"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "4 – Client error" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_4 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "4 – Client error" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = sendungsnummern[y][0].split(';')[1] + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_4, custom_filename))
            os.makedirs(custom_tmp_dir_4, exist_ok=True)
            index=1
            while custom_filepath.exists():
                custom_filename = sendungsnummern[y][0].split(';')[1] + "_" + str(index) + ".tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_4, custom_filename))
                os.makedirs(custom_tmp_dir_4, exist_ok=True)
                index+=1
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            if response.json()["detail"] == "Too many requests within defined time period, please try again later.":
                count_clienterror = count_clienterror + 1
                if count_clienterror == clienterror_tolerance:
                    source_dir = read_config('directories', 'sendungsnummern')
                    destination_dir = read_config('directories', 'archiv')
                    if x != 0:
                        print()
                        print()
                        print()
                    for i in range(x):
                        csv_file = pulls[i]
                        source_path = os.path.join(source_dir, csv_file)
                        destination_path = os.path.join(destination_dir, csv_file)
                        shutil.move(source_path, destination_path)
                        print(f'Moved: {csv_file}')
                        print()
                    print()
                    print()
                    print()
                    sys.exit() ## ##
                else:
                    count_servererror = 0
                    time.sleep(1)
                    continue
            elif response.json()["detail"] == "No shipment with given tracking number found." and sendungsnummern[y][0].split(';')[1][0].isdigit():
                if notFound_consecutive == 0:
                    leading_zero = "0" + sendungsnummern[y][0].split(';')[1]
                    notFound_consecutive = notFound_consecutive + 1
                    check_notFound = True
                    time.sleep(1)
                    continue
        elif int(str(response.status_code)[:1]) == 5:
            parent_directory_1 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "5 – Server error"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "5 – Server error" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_5 = Path(read_config('directories', 'logs')) / "dhl_tracking" / "5 – Server error" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = sendungsnummern[y][0].split(';')[1] + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_5, custom_filename))
            os.makedirs(custom_tmp_dir_5, exist_ok=True)
            index=1
            while custom_filepath.exists():
                custom_filename = sendungsnummern[y][0].split(';')[1] + "_" + str(index) + ".tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_5, custom_filename))
                os.makedirs(custom_tmp_dir_5, exist_ok=True)
                index+=1
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            count_servererror = count_servererror + 1
            if count_servererror == servererror_tolerance:
                source_dir = read_config('directories', 'sendungsnummern')
                destination_dir = read_config('directories', 'archiv')
                if x != 0:
                    print()
                    print()
                    print()
                for i in range(x):
                    csv_file = pulls[i]
                    source_path = os.path.join(source_dir, csv_file)
                    destination_path = os.path.join(destination_dir, csv_file)
                    shutil.move(source_path, destination_path)
                    print(f'Moved: {csv_file}')
                    print()
                print()
                print()
                print()
                sys.exit()
            else:
                count_clienterror = 0
                time.sleep(1)
                continue
        else:
            shipment = response.json()['shipments'][0]
            status_section = shipment['status']
            timestamp = status_section['timestamp'][:19]
            description = status_section['description']
            status = status_section['status']
            first_found = update_csv(pulls[x], y, 2, status, first_found)
            first_found = update_csv(pulls[x], y, 3, description, first_found)
            first_found = update_csv(pulls[x], y, 4, timestamp, first_found)

        count_clienterror = 0
        count_servererror = 0
        notFound_consecutive = 0
        check_notFound = False

        y += 1

        time.sleep(1)

print()
print()
print()
source_dir = read_config('directories', 'sendungsnummern')
destination_dir = read_config('directories', 'archiv')
for csv_file in pulls:
    source_path = os.path.join(source_dir, csv_file)
    destination_path = os.path.join(destination_dir, csv_file)
    shutil.move(source_path, destination_path)
    print(f'Moved: {csv_file}')
print()
print()
print()
print()
sys.exit()