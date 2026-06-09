# -*- coding: utf-8 -*-

import os
import sys
import time
import shutil
import requests
import csv
#import chardet
from datetime import datetime
from pathlib import Path
from configobj import ConfigObj

from requests_toolbelt.utils import dump




## read config
def read_config(section, key):
    config = ConfigObj(os.path.realpath(sys.argv[0]).replace("purchase_order_v1.py", "config.ini"))
    config[section] = config.get(section, {})
    value = config[section][key]
    return value

## iterate and list folder
def list_folder():
    directory = Path(read_config('directories', 'x.export.abas2osapiens'))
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
        print("Keine Lieferungen erfasst")
        print()
        print()
        print()
        print()
        sys.exit()
    return pulls



## read csv
def read_csv(file_name):
    filename = read_config('directories', 'x.export.abas2osapiens') + file_name
    rows = []
    '''
    with open(filename, 'rb') as f:
        rawdata = f.read(10000)  # Read first 10KB or so
        result = chardet.detect(rawdata)
        encoding = result['encoding']
    print(f"Detected encoding: {encoding}")
    '''
    try:
        with open(filename, 'r', encoding='utf-8') as csvfile:
            csvreader = csv.reader(csvfile)
            for row in csvreader:
                rows.append(row)
    except UnicodeDecodeError:
        print("UTF-8 decode failed, trying ISO-8859-1")
        with open(filename, 'r', encoding='iso-8859-1') as csvfile:
            csvreader = csv.reader(csvfile)
            for row in csvreader:
                rows.append(row)
    '''
    with open(filename, 'r', encoding=encoding) as csvfile:
    #with open(filename, 'r', encoding='utf-8', errors='replace') as csvfile:
        csvreader = csv.reader(csvfile)
        for row in csvreader:
            rows.append(row)
    '''
    sumPositions = 0
    for row in rows:
        sumPositions=sumPositions+1
    w, h = 1, sumPositions
    positions = [[0 for sumPositions in range(w)] for y in range(h)]
    y=0
    for row in rows:
        for col in row:
            positions[y][0] = ("%10s" % col)
        y=y+1
    reset=1
    orderList = []
    for x in range(1, len(rows)):
        if x == len(rows) - 1:
            if positions[x][0].split(';')[0] == positions[x-1][0].split(';')[0]:
                #print(str(x+1))
                reset = reset + 1
                orderList.append(reset)
            else:
                #print(str(x+1))
                orderList.append(reset)
                orderList.append(1)
        elif positions[x][0].split(';')[0] == positions[x-1][0].split(';')[0]:
            reset = reset + 1
        else:
            orderList.append(reset)
            reset=1
    return positions, orderList




if read_config("Osapiens_REST", "toggle") == 0:
    host = read_config("Osapiens_REST", "host_0")
    headers = {
        "Authorization": "Basic " + read_config("Osapiens_REST", "token_0")
    }
elif read_config("Osapiens_REST", "toggle") == 1:
    host = read_config("Osapiens_REST", "host_1")
    headers = {
        "Authorization": "Basic " + read_config("Osapiens_REST", "token_1")
    }
else:
    host = read_config("Osapiens_REST", "host_1")
    headers = {
        "Authorization": "Basic " + read_config("Osapiens_REST", "token_1")
    }

pulls = list_folder()

logs_timestamp_1 = datetime.today().strftime('%d.%m.%Y')
logs_timestamp_2 = datetime.now().strftime("%H:%M:%S").replace(':', ';')[0:5]




print()
for z in range(len(pulls)):

    print()
    print()
    print()
    print("File: " + pulls[z])
    positions, orderList = read_csv(pulls[z])
    print(str(len(orderList)) + " " + str(orderList))
    print()

    #check_first_line = False
    x = 0
    for order in orderList:

        '''
        if check_first_line == True:
            if positions[x][0].split(';')[3] == 1:
                pass
            check_first_line = False
        '''
        '''
        if positions[x][0].split(';')[1] == '':
            check_first_line = True
            x = x + 1
            continue
        '''
        if positions[x][0].split(';')[1] == '':
            #print(str(x+1))
            #input()
            break

        query = [{}]
        query[0]["purchaseOrderId"] = positions[x][0].split(';')[0]

        try:
            query[0]["purchaseOrderDate"] = str(datetime.strptime(positions[x][0].split(';')[1], '%d.%m.%Y %H:%M:%S').date())
        except ValueError:
            query[0]["purchaseOrderDate"] = str(datetime.strptime(positions[x][0].split(';')[1], '%d.%m.%Y %H:%M').date())

        query[0]["supplierBusinessPartnerId"] = positions[x][0].split(';')[2]
        query[0]["itemList"] = []
        for y in range(order):
            line = {
                       "itemKey": positions[x][0].split(';')[3],
                       "productId": positions[x][0].split(';')[4],
                       "itemDescription": positions[x][0].split(';')[5],
                       "itemQuantity": int(positions[x][0].split(';')[6]),
                       "itemUnitCode": positions[x][0].split(';')[7]
                   }
            query[0]["itemList"].append(line)
            x = x + 1

        #purchaseOrders: feed order details @ osapiens HUB EUDR (https://preprod.osapiens.cloud/portal/portal.html?app-route-hash=%252FpurchaseOrders#WEB_EUDR/vcm-morgenthaler/eu-deforestation-regulation)
        retries = int(read_config('request_handling', 'retries'))
        timeout = float(read_config('request_handling', 'timeout_request')), float(read_config('request_handling', 'timeout_response'))
        attempts = []
        for attempt in range(1, retries + 1):
            try:
                response = requests.post(host + "api_v1_purchaseorders", headers=headers, json=query, timeout=timeout)
                break
            except (requests.ConnectionError, requests.Timeout) as e:
                print(f"! Attempt {attempt} failed on PurchaseOrder: \n" + str({e}))
                print()
                attempts.append("Attempt " + str(attempt) + ":\n")
                attempts.append(str({e}) + "\n\n")
                if attempt < retries:
                    time.sleep(1)
                else:
                    print("! All attempts failed")
                    parent_directory_1 = Path(read_config('directories', 'logs')) / "purchase_order" / "Connection and Timeouts"
                    folder_path_1 = parent_directory_1 / logs_timestamp_1
                    folder_path_1.mkdir(parents=True, exist_ok=True)
                    parent_directory_2 = Path(read_config('directories', 'logs')) / "purchase_order" / "Connection and Timeouts" / logs_timestamp_1
                    folder_path_2 = parent_directory_2 / logs_timestamp_2
                    folder_path_2.mkdir(parents=True, exist_ok=True)
                    custom_tmp_dir_6 = Path(read_config('directories', 'logs')) / "purchase_order" / "Connection and Timeouts" / logs_timestamp_1 / logs_timestamp_2
                    custom_filename = "failed_connection_or_timeout.tmp"
                    custom_filepath = Path(os.path.join(custom_tmp_dir_6, custom_filename))
                    os.makedirs(custom_tmp_dir_6, exist_ok=True)
                    with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                        for i in range(0, len(attempts), 2):
                            tmp_file.write(str(attempts[i]))
                            tmp_file.write(str(attempts[i+1]))
                    source_dir = read_config('directories', 'x.export.abas2osapiens')
                    destination_dir = read_config('directories', 'archiv')
                    if z != 0:
                        print()
                        print()
                        print()
                        print()
                    for i in range(z):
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
                print(f"! Invalid or missing URL (host) on PurchaseOrder: \n" + str({e}))
                parent_directory_1 = Path(read_config('directories', 'logs')) / "purchase_order" / "Invalid or missing URL (host)"
                folder_path_1 = parent_directory_1 / logs_timestamp_1
                folder_path_1.mkdir(parents=True, exist_ok=True)
                parent_directory_2 = Path(read_config('directories', 'logs')) / "purchase_order" / "Invalid or missing URL (host)" / logs_timestamp_1
                folder_path_2 = parent_directory_2 / logs_timestamp_2
                folder_path_2.mkdir(parents=True, exist_ok=True)
                custom_tmp_dir_7 = Path(read_config('directories', 'logs')) / "purchase_order" / "Invalid or missing URL (host)" / logs_timestamp_1 / logs_timestamp_2
                custom_filename = "invalid_or_missing_URL(host).tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_7, custom_filename))
                os.makedirs(custom_tmp_dir_7, exist_ok=True)
                with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                    tmp_file.write(str({e}))
                source_dir = read_config('directories', 'x.export.abas2osapiens')
                destination_dir = read_config('directories', 'archiv')
                if z != 0:
                    print()
                    print()
                    print()
                    print()
                for i in range(z):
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
        try:
            print(str(response.json()))
            print()
        except ValueError:
            print(str(response.text))
            print()

        if int(str(response.status_code)[:1]) == 3:
            parent_directory_1 = Path(read_config('directories', 'logs')) / "purchase_order" / "3 – Redirection"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs')) / "purchase_order" / "3 – Redirection" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_3 = Path(read_config('directories', 'logs')) / "purchase_order" / "3 – Redirection" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = positions[x-order][0].split(';')[0] + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_3, custom_filename))
            os.makedirs(custom_tmp_dir_3, exist_ok=True)
            index=1
            while custom_filepath.exists():
                custom_filename = positions[x-order][0].split(';')[0] + "_" + str(index) + ".tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_3, custom_filename))
                os.makedirs(custom_tmp_dir_3, exist_ok=True)
                index+=1
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
        elif int(str(response.status_code)[:1]) == 4:
            parent_directory_1 = Path(read_config('directories', 'logs')) / "purchase_order" / "4 – Client error"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs')) / "purchase_order" / "4 – Client error" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_4 = Path(read_config('directories', 'logs')) / "purchase_order" / "4 – Client error" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = positions[x-order][0].split(';')[0] + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_4, custom_filename))
            os.makedirs(custom_tmp_dir_4, exist_ok=True)
            index=1
            while custom_filepath.exists():
                custom_filename = positions[x-order][0].split(';')[0] + "_" + str(index) + ".tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_4, custom_filename))
                os.makedirs(custom_tmp_dir_4, exist_ok=True)
                index+=1
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
        elif int(str(response.status_code)[:1]) == 5:
            parent_directory_1 = Path(read_config('directories', 'logs')) / "purchase_order" / "5 – Server error"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs')) / "purchase_order" / "5 – Server error" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_5 = Path(read_config('directories', 'logs')) / "purchase_order" / "5 – Server error" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = positions[x-order][0].split(';')[0] + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_5, custom_filename))
            os.makedirs(custom_tmp_dir_5, exist_ok=True)
            index=1
            while custom_filepath.exists():
                custom_filename = positions[x-order][0].split(';')[0] + "_" + str(index) + ".tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_5, custom_filename))
                os.makedirs(custom_tmp_dir_5, exist_ok=True)
                index+=1
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
        elif response.json()[0]['statusCode'] == 'error':
            parent_directory_1 = Path(read_config('directories', 'logs')) / "purchase_order" / "2 – errorCodes"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs')) / "purchase_order" / "2 – errorCodes" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_8 = Path(read_config('directories', 'logs')) / "purchase_order" / "2 – errorCodes" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = positions[x-order][0].split(';')[0] + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_8, custom_filename))
            os.makedirs(custom_tmp_dir_8, exist_ok=True)
            index=1
            while custom_filepath.exists():
                custom_filename = positions[x-order][0].split(';')[0] + "_" + str(index) + ".tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_8, custom_filename))
                os.makedirs(custom_tmp_dir_8, exist_ok=True)
                index+=1
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))

        time.sleep(1)

print()
print()
print()
source_dir = read_config('directories', 'x.export.abas2osapiens')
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
sys.exit() ## ##