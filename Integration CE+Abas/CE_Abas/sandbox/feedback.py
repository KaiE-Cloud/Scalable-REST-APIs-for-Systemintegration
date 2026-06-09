# -*- coding: utf-8 -*-

import os
import sys
import csv
import time
import shutil
import requests
from configobj import ConfigObj
from pathlib import Path
#from crontab import CronTab
from datetime import datetime

from requests_toolbelt.utils import dump

import smtplib
#from smtplib import SMTPException

from email.mime.text import MIMEText
from email.mime.multipart import MIMEMultipart




## pagination to iterate for specific order
def find_Order(apikey, merchant_order_no, host, timeout):
    page = 1
    page_size = 100
    found_order = None
    while True:
        try:
            response = requests.get(
                f"{host}orders",
                params={
                    "apikey": apikey,
                    "merchantOrderNo": merchant_order_no,
                    "searchon": "MerchantOrderNo",
                    "page": page,
                    "pagesize": page_size
                },
                timeout=timeout
            )
        except:
            found_order = merchant_order_no + " – Fehler während der Abfrage von Status. Bestellung sollte geprüft werden\n"
            break
        if int(str(response.status_code)[:1]) == 2:
            data = response.json()
            for order in data.get("Content", []):
                if order["MerchantOrderNo"] == merchant_order_no:
                    found_order = order
                    break
            if found_order or not data.get("Content") or not data.get("TotalCount"):
                break
        else:
            found_order = merchant_order_no + " – Fehler während der Abfrage von Status. Bestellung sollte geprüft werden\n"
            break
        page += 1
    return found_order

## iterate and list folder
def list_folder():
    directory = Path(read_config('directories', 'pulls'))
    pulls = []
    for csv_file in directory.iterdir():
        if csv_file.is_file() and csv_file.suffix.lower() == '.csv':
            pulls.append(csv_file.name)
    ## check for acknowledged orders
    if pulls == []:
        print("Keine DESADV zum übermitteln")
        print("\n\n\n\n")
        sys.exit()
    return pulls

## read csv
def read_csv(file_name):
    filename = read_config('directories', 'pulls') + file_name
    fields = []
    rows = []
    with open(filename, 'r', encoding='utf-8') as csvfile:
        csvreader = csv.reader(csvfile)
        fields = next(csvreader)
        for row in csvreader:
            rows.append(row)
    head = ''.join(field for field in fields)
    shipmentLinesTotal = 0
    for row in rows[:100]:
        shipmentLinesTotal=shipmentLinesTotal+1
    w, h = 1, shipmentLinesTotal
    orderPosition = [[0 for shipmentLinesTotal in range(w)] for y in range(h)]
    y=0
    for row in rows[:100]:
        for col in row:
            orderPosition[y][0] = ("%10s" % col)
        y=y+1
    return head, shipmentLinesTotal, orderPosition

## read config
def read_config(section, key):
    config = ConfigObj(os.path.realpath(sys.argv[0]).replace("feedback.py", "config.ini"))
    config[section] = config.get(section, {})
    value = config[section][key]
    return value




# CE-REST
host = read_config('CE_REST', 'host')
apikey = read_config('CE_REST', 'apikey')

# SMTP
SMTP_SERVER = read_config('SMTP', 'smtp_server')
SMTP_PORT = int(read_config('SMTP', 'smtp_port'))
EMAIL_ADDRESS = read_config('SMTP', 'sender_email')
EMAIL_PASSWORD = read_config('SMTP', 'sender_password')
to_email = read_config('SMTP', 'recipient_feedback')
cc_email = read_config('SMTP', 'cc_feedback')




print("\n\n\n\n")
print("Konfigurationseigenschaften:\n")
print("CE-REST Host:          " + host)
print("CE-REST API-Schlüssel: " + apikey)
print("SMTP Server:           " + SMTP_SERVER)
print("SMTP Port:             " + str(SMTP_PORT))
print("Email Absender:        " + EMAIL_ADDRESS)
print("Email Passwort:        " + EMAIL_PASSWORD)
print("Email Empfänger:       " + to_email)
print("Email Cc:              " + cc_email)
print("\n\n\n\n")




pulls = list_folder()




for x in range(len(pulls)):
    head, shipmentLinesTotal, orderPosition = read_csv(pulls[x])
    print("File      – " + pulls[x])
    try:
        print("Kopf      – " + "MSN: " + head.split(';')[1] + "; MON: " + head.split(';')[2] + "; additionalProp3: " + head.split(';')[5] + "; TTN: " + head.split(';')[6] + "; Method: " + head.split(';')[9] + "; CountryCode: " + head.split(';')[10] + "; ShipmentDate: " + str(datetime.strptime(head.split(';')[11], '%Y-%m-%d').date()))
    except:
        print("Kopf      – " + "MSN: " + head.split(';')[1] + "; MON: " + head.split(';')[2] + "; additionalProp3: " + head.split(';')[5] + "; TTN: " + head.split(';')[6] + "; Method: " + head.split(';')[9] + "; CountryCode: " + head.split(';')[10] + "; ShipmentDate: " + str(datetime.strptime(head.split(';')[11], '%d.%m.%Y').date()))
    for y in range(shipmentLinesTotal):
        print("Position" + str(y+1) + " – MPN: " + orderPosition[y][0].split(';')[1] + "; Quantity: " + orderPosition[y][0].split(';')[2])
    print()
print("\n\n")




logs_timestamp_1 = datetime.today().strftime('%d.%m.%Y')
logs_timestamp_2 = datetime.now().strftime("%H:%M:%S").replace(':', ';')[0:5]




checkStatus = False
oS = []

x=0
while x != len(pulls):
    head, shipmentLinesTotal, orderPosition = read_csv(pulls[x])
    try:
        shipmentDate = str(datetime.strptime(head.split(';')[11], '%Y-%m-%d').date()) + "T12:00:00.168Z"
        #print(shipmentDate)
        #print(datetime.strptime(head.split(';')[11], '%Y-%m-%d').date().isoformat() + "T12:00:00.168Z")
        #input()
    except:
        shipmentDate = str(datetime.strptime(head.split(';')[11], '%d.%m.%Y').date()) + "T12:00:00.168Z"
        #print(shipmentDate)
        #print(datetime.strptime(head.split(';')[11], '%d.%m.%Y').date().isoformat() + "T12:00:00.168Z")
        #input()
    if shipmentLinesTotal > 1:
        query = {}
        query["MerchantShipmentNo"] = head.split(';')[1]
        query["MerchantOrderNo"] = head.split(';')[2]
        query["Lines"] = []
        for y in range(shipmentLinesTotal):
            line = {
                       "MerchantProductNo": orderPosition[y][0].split(';')[1],
                       "ExtraData": {
                           "additionalProp1": None,
                           "additionalProp2": None,
                           "additionalProp3": None
                       },
                       "Quantity": int(orderPosition[y][0].split(';')[2])
                   }
            query["Lines"].append(line)
        query["ExtraData"] = {
                                 #"additionalProp1": None,
                                 #"additionalProp2": None,
                                 "additionalProp3": head.split(';')[5]
                             }
        query["TrackTraceNo"] = head.split(';')[6]
        query["TrackTraceUrl"] = None
        query["ReturnTrackTraceNo"] = None
        query["Method"] = head.split(';')[9]
        query["ShippedFromCountryCode"] = "DE"
        query["ShippedFromStockLocationId"] = None
        query["ShipmentDate"] = shipmentDate
    else:
        query = {
                    "MerchantShipmentNo": head.split(';')[1],
                    "MerchantOrderNo": head.split(';')[2],
                    "Lines": [
                        {
                            "MerchantProductNo": orderPosition[0][0].split(';')[1],
                            "ExtraData": {
                                "additionalProp1": None,
                                "additionalProp2": None,
                                "additionalProp3": None
                            },
                            "Quantity": int(orderPosition[0][0].split(';')[2])
                        }
                    ],
                    "ExtraData": {
                        #"additionalProp1": None,
                        #"additionalProp2": None,
                        "additionalProp3": head.split(';')[5]
                    },
                    "TrackTraceNo": head.split(';')[6],
                    "TrackTraceUrl": None,
                    "ReturnTrackTraceNo": None,
                    "Method": head.split(';')[9],
                    "ShippedFromCountryCode": "DE",
                    "ShippedFromStockLocationId": None,
                    "ShipmentDate": shipmentDate
                }

    retries = int(read_config('request_handling', 'retries'))
    timeout = float(read_config('request_handling', 'timeout_request')), float(read_config('request_handling', 'timeout_response'))
    attempts = []
    for attempt in range(1, retries + 1):
        try:
            response = requests.post(host + 'shipments?apikey=' + apikey, json=query, timeout=timeout)
            break
        except (requests.ConnectionError, requests.Timeout) as e:
            print()
            print(f"! Attempt {attempt} failed on Shipment: \n" + str({e}) + "\n")
            attempts.append("Attempt " + str(attempt) + ":\n")
            attempts.append(str({e}) + "\n\n")
            if attempt < retries:
                time.sleep(1)
            else:
                print("\n\n! All attempts failed")
                parent_directory_1 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "Connection and Timeouts"
                folder_path_1 = parent_directory_1 / logs_timestamp_1
                folder_path_1.mkdir(parents=True, exist_ok=True)
                parent_directory_2 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "Connection and Timeouts" / logs_timestamp_1
                folder_path_2 = parent_directory_2 / logs_timestamp_2
                folder_path_2.mkdir(parents=True, exist_ok=True)
                custom_tmp_dir_6 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "Connection and Timeouts" / logs_timestamp_1 / logs_timestamp_2
                custom_filename = "failed_connection_or_timeout.tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_6, custom_filename))
                os.makedirs(custom_tmp_dir_6, exist_ok=True)
                with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                    for i in range(0, len(attempts), 2):
                        tmp_file.write(str(attempts[i]))
                        tmp_file.write(str(attempts[i+1]))
                if read_config('SMTP', 'toggle') == "on":
                    subject = "Failed Connection or Timeout on Shipment at " + logs_timestamp_1 + "_" + logs_timestamp_2.replace(';', ':')
                    body = ''.join(attempts)
                    msg = MIMEMultipart()
                    msg["From"] = EMAIL_ADDRESS
                    msg["To"] = to_email
                    msg['CC'] = cc_email
                    msg["Subject"] = subject
                    msg.attach(MIMEText(body, "plain"))
                    recipients = [to_email] + [cc_email]
                    try:
                        if SMTP_PORT == 25:
                            server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                        elif SMTP_PORT == 465:
                            server = smtplib.SMTP_SSL(SMTP_SERVER, SMTP_PORT)
                        elif SMTP_PORT == 587:
                            server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                            server.starttls()
                        else:
                            raise ValueError
                        if EMAIL_PASSWORD:
                            server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                        server.sendmail(EMAIL_ADDRESS, recipients, msg.as_string())
                        server.quit()
                        print("\nEmail sent successfully")
                    except Exception as e:
                        print(f"\n! Error sending email: {e}")
                source_dir = read_config('directories', 'pulls')
                destination_dir = read_config('directories', 'archiv')
                if x != 0:
                    print("\n\n\n\n")
                for i in range(x):
                    csv_file = pulls[i]
                    source_path = os.path.join(source_dir, csv_file)
                    destination_path = os.path.join(destination_dir, csv_file)
                    shutil.move(source_path, destination_path)
                    print(f'Moved: {csv_file}')
                print("\n\n\n\n")
                sys.exit() ## ##
        except (requests.exceptions.MissingSchema, requests.exceptions.InvalidURL) as e:
            print()
            print(f"! Invalid or missing URL (host) on Shipment: \n" + str({e}))
            parent_directory_1 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "Invalid or missing URL (host)"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "Invalid or missing URL (host)" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_7 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "Invalid or missing URL (host)" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = "invalid_or_missing_URL(host).tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_7, custom_filename))
            os.makedirs(custom_tmp_dir_7, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(str({e}))
            if read_config('SMTP', 'toggle') == "on":
                subject = "Invalid or missing URL (host) on Shipment at " + logs_timestamp_1 + "_" + logs_timestamp_2.replace(';', ':')
                body = str({e})
                msg = MIMEMultipart()
                msg["From"] = EMAIL_ADDRESS
                msg["To"] = to_email
                msg['CC'] = cc_email
                msg["Subject"] = subject
                msg.attach(MIMEText(body, "plain"))
                recipients = [to_email] + [cc_email]
                try:
                    if SMTP_PORT == 25:
                        server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                    elif SMTP_PORT == 465:
                        server = smtplib.SMTP_SSL(SMTP_SERVER, SMTP_PORT)
                    elif SMTP_PORT == 587:
                        server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                        server.starttls()
                    else:
                        raise ValueError
                    if EMAIL_PASSWORD:
                        server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                    server.sendmail(EMAIL_ADDRESS, recipients, msg.as_string())
                    server.quit()
                    print("\nEmail sent successfully")
                except Exception as e:
                    print(f"\n! Error sending email: {e}")
            source_dir = read_config('directories', 'pulls')
            destination_dir = read_config('directories', 'archiv')
            if x != 0:
                print("\n\n\n\n")
            for i in range(x):
                csv_file = pulls[i]
                source_path = os.path.join(source_dir, csv_file)
                destination_path = os.path.join(destination_dir, csv_file)
                shutil.move(source_path, destination_path)
                print(f'Moved: {csv_file}')
            print("\n\n\n\n")
            sys.exit() ## ##

    try:
        print()
        print(str(response.json()))
    except ValueError:
        print()
        print(str(response.text))

    if int(str(response.status_code)[:1]) == 3:
        checkStatus = True
        oS.append(head.split(';')[2])
        parent_directory_1 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "3 – Redirection"
        folder_path_1 = parent_directory_1 / logs_timestamp_1
        folder_path_1.mkdir(parents=True, exist_ok=True)
        parent_directory_2 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "3 – Redirection" / logs_timestamp_1
        folder_path_2 = parent_directory_2 / logs_timestamp_2
        folder_path_2.mkdir(parents=True, exist_ok=True)
        custom_tmp_dir_3 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "3 – Redirection" / logs_timestamp_1 / logs_timestamp_2
        custom_filename = head.split(';')[1] + ".tmp"
        custom_filepath = Path(os.path.join(custom_tmp_dir_3, custom_filename))
        os.makedirs(custom_tmp_dir_3, exist_ok=True)
        index=1
        while custom_filepath.exists():
            custom_filename = head.split(';')[1] + "_" + str(index) + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_3, custom_filename))
            os.makedirs(custom_tmp_dir_3, exist_ok=True)
            index+=1
        with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
            tmp_file.write(dump.dump_all(response).decode("utf-8"))
        if read_config('SMTP', 'toggle') == "on":
            subject = "CE_Shipment – Redirection on MSN " + head.split(';')[1]
            body = dump.dump_all(response).decode("utf-8")
            msg = MIMEMultipart()
            msg["From"] = EMAIL_ADDRESS
            msg["To"] = to_email
            msg['CC'] = cc_email
            msg["Subject"] = subject
            msg.attach(MIMEText(body, "plain"))
            recipients = [to_email] + [cc_email]
            try:
                if SMTP_PORT == 25:
                    server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                elif SMTP_PORT == 465:
                    server = smtplib.SMTP_SSL(SMTP_SERVER, SMTP_PORT)
                elif SMTP_PORT == 587:
                    server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                    server.starttls()
                else:
                    raise ValueError
                if EMAIL_PASSWORD:
                    server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                server.sendmail(EMAIL_ADDRESS, recipients, msg.as_string())
                server.quit()
                print("Email sent successfully")
            except Exception as e:
                print(f"! Error sending email: {e}")
    elif int(str(response.status_code)[:1]) == 4:
        checkStatus = True
        oS.append(head.split(';')[2])
        parent_directory_1 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "4 – Client error"
        folder_path_1 = parent_directory_1 / logs_timestamp_1
        folder_path_1.mkdir(parents=True, exist_ok=True)
        parent_directory_2 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "4 – Client error" / logs_timestamp_1
        folder_path_2 = parent_directory_2 / logs_timestamp_2
        folder_path_2.mkdir(parents=True, exist_ok=True)
        custom_tmp_dir_4 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "4 – Client error" / logs_timestamp_1 / logs_timestamp_2
        custom_filename = head.split(';')[1] + ".tmp"
        custom_filepath = Path(os.path.join(custom_tmp_dir_4, custom_filename))
        os.makedirs(custom_tmp_dir_4, exist_ok=True)
        index=1
        while custom_filepath.exists():
            custom_filename = head.split(';')[1] + "_" + str(index) + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_4, custom_filename))
            os.makedirs(custom_tmp_dir_4, exist_ok=True)
            index+=1
        with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
            tmp_file.write(dump.dump_all(response).decode("utf-8"))
        if read_config('SMTP', 'toggle') == "on":
            subject = "CE_Shipment – Client error on MSN " + head.split(';')[1]
            body = dump.dump_all(response).decode("utf-8")
            msg = MIMEMultipart()
            msg["From"] = EMAIL_ADDRESS
            msg["To"] = to_email
            msg['CC'] = cc_email
            msg["Subject"] = subject
            msg.attach(MIMEText(body, "plain"))
            recipients = [to_email] + [cc_email]
            try:
                if SMTP_PORT == 25:
                    server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                elif SMTP_PORT == 465:
                    server = smtplib.SMTP_SSL(SMTP_SERVER, SMTP_PORT)
                elif SMTP_PORT == 587:
                    server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                    server.starttls()
                else:
                    raise ValueError
                if EMAIL_PASSWORD:
                    server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                server.sendmail(EMAIL_ADDRESS, recipients, msg.as_string())
                server.quit()
                print("Email sent successfully")
            except Exception as e:
                print(f"! Error sending email: {e}")
    elif int(str(response.status_code)[:1]) == 5:
        checkStatus = True
        oS.append(head.split(';')[2])
        parent_directory_1 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "5 – Server error"
        folder_path_1 = parent_directory_1 / logs_timestamp_1
        folder_path_1.mkdir(parents=True, exist_ok=True)
        parent_directory_2 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "5 – Server error" / logs_timestamp_1
        folder_path_2 = parent_directory_2 / logs_timestamp_2
        folder_path_2.mkdir(parents=True, exist_ok=True)
        custom_tmp_dir_5 = Path(read_config('directories', 'logs_feedback')) / "shipment" / "5 – Server error" / logs_timestamp_1 / logs_timestamp_2
        custom_filename = head.split(';')[1] + ".tmp"
        custom_filepath = Path(os.path.join(custom_tmp_dir_5, custom_filename))
        os.makedirs(custom_tmp_dir_5, exist_ok=True)
        index=1
        while custom_filepath.exists():
            custom_filename = head.split(';')[1] + "_" + str(index) + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_5, custom_filename))
            os.makedirs(custom_tmp_dir_5, exist_ok=True)
            index+=1
        with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
            tmp_file.write(dump.dump_all(response).decode("utf-8"))
        if read_config('SMTP', 'toggle') == "on":
            subject = "CE_Shipment – Server error on MSN " + head.split(';')[1]
            body = dump.dump_all(response).decode("utf-8")
            msg = MIMEMultipart()
            msg["From"] = EMAIL_ADDRESS
            msg["To"] = to_email
            msg['CC'] = cc_email
            msg["Subject"] = subject
            msg.attach(MIMEText(body, "plain"))
            recipients = [to_email] + [cc_email]
            try:
                if SMTP_PORT == 25:
                    server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                elif SMTP_PORT == 465:
                    server = smtplib.SMTP_SSL(SMTP_SERVER, SMTP_PORT)
                elif SMTP_PORT == 587:
                    server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                    server.starttls()
                else:
                    raise ValueError
                if EMAIL_PASSWORD:
                    server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                server.sendmail(EMAIL_ADDRESS, recipients, msg.as_string())
                server.quit()
                print("Email sent successfully")
            except Exception as e:
                print(f"! Error sending email: {e}")

    #print("\n")

    x=x+1

    time.sleep(1)

body_oS = ""
for x in range(len(oS)):
    found_order = find_Order(apikey, oS[x], host, timeout)
    try:
        body_oS = body_oS + oS[x] + " – " + found_order["Status"] + "\n"
    except TypeError:
        body_oS = body_oS + found_order

if read_config('SMTP', 'toggle') == "on" and checkStatus == True:
    subject = "Status der fehlgemeldeten Lieferavis am " + logs_timestamp_1 + "_" + logs_timestamp_2.replace(';', ':')
    body = str(body_oS)
    msg = MIMEMultipart()
    msg["From"] = EMAIL_ADDRESS
    msg["To"] = to_email
    msg['CC'] = cc_email
    msg["Subject"] = subject
    msg.attach(MIMEText(body, "plain"))
    recipients = [to_email] + [cc_email]
    try:
        if SMTP_PORT == 25:
            server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
        elif SMTP_PORT == 465:
            server = smtplib.SMTP_SSL(SMTP_SERVER, SMTP_PORT)
        elif SMTP_PORT == 587:
            server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
            server.starttls()
        else:
            raise ValueError
        if EMAIL_PASSWORD:
            server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
        server.sendmail(EMAIL_ADDRESS, recipients, msg.as_string())
        server.quit()
        print("\n\n\n\n")
        print("Email sent successfully")
    except Exception as e:
        print("\n\n\n\n")
        print(f"! Error sending email: {e}")

print("\n\n\n\n")
source_dir = read_config('directories', 'pulls')
destination_dir = read_config('directories', 'archiv')
for csv_file in pulls:
    source_path = os.path.join(source_dir, csv_file)
    destination_path = os.path.join(destination_dir, csv_file)
    shutil.move(source_path, destination_path)
    print(f'Moved: {csv_file}')

print("\n\n\n\n")
print("DESADV wurden übermittelt")
print("\n\n\n\n")
sys.exit() ## ##