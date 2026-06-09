# -*- coding: utf-8 -*-

import os
import sys
import csv
import time
import shutil
import requests
import configparser
from pathlib import Path
#from crontab import CronTab
from datetime import datetime

from requests_toolbelt.utils import dump

import smtplib
#from smtplib import SMTPException

from email.mime.text import MIMEText
from email.mime.multipart import MIMEMultipart




## iterate and list folder
def list_folder():
    directory = Path(read_config('directories', 'pulls'))
    pulls = []
    for csv_file in directory.glob('*.CSV'):
        pulls.append(csv_file.name)
    ## check for acknowledged orders
    if pulls == []:
        print("Keine bestätigten Bestellungen")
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
    config = configparser.ConfigParser()
    config.read(os.path.realpath(sys.argv[0]).replace("feedback.py", "config.ini"))
    value = config.get(section, key)
    return value




# CE REST
host = read_config('CE_REST', 'host')
apikey = read_config('CE_REST', 'apikey')


# SMTP
SMTP_SERVER = read_config('SMTP', 'smtp_server')
SMTP_PORT = int(read_config('SMTP', 'smtp_port'))
EMAIL_ADDRESS = read_config('SMTP', 'sender_email')
EMAIL_PASSWORD = read_config('SMTP', 'sender_password')
to_email = read_config('SMTP', 'recipient')
cc_email = read_config('SMTP', 'cc')




print("\n\n\n\n")
print("Konfigurationseigenschaften:\n")
print("CE REST Host:          " + host)
print("CE REST API-Schlüssel: " + apikey)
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
    print("\n")
print("\n\n")




logs_timestamp_1 = datetime.today().strftime('%d.%m.%Y')
logs_timestamp_2 = datetime.now().strftime("%H:%M:%S").replace(':', ';')[0:5]




x=0
while x != len(pulls):
    head, shipmentLinesTotal, orderPosition = read_csv(pulls[x])
    try:
        shipmentDate = str(datetime.strptime(head.split(';')[11], '%Y-%m-%d').date()) + "T12:00:00.168Z"
    except:
        shipmentDate = str(datetime.strptime(head.split(';')[11], '%d.%m.%Y').date()) + "T12:00:00.168Z"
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

    response = requests.post(host + 'v2/shipments?apikey=' + apikey, json=query)
    print("\n")
    print(response.json())

    if int(str(response.status_code)[:1]) == 3:
        #parent_directory_1 = Path(read_config('directories', 'logs') + "shipment\\3 – Redirection")
        parent_directory_1 = Path(read_config('directories', 'logs')) / "shipment" / "3 – Redirection"
        folder_path_1 = parent_directory_1 / logs_timestamp_1
        folder_path_1.mkdir(parents=True, exist_ok=True)
        #parent_directory_2 = Path(read_config('directories', 'logs') + "shipment\\3 – Redirection\\" + logs_timestamp_1)
        parent_directory_2 = Path(read_config('directories', 'logs')) / "shipment" / "3 – Redirection" / logs_timestamp_1
        folder_path_2 = parent_directory_2 / logs_timestamp_2
        folder_path_2.mkdir(parents=True, exist_ok=True)
        #custom_tmp_dir_3 = read_config('directories', 'logs') + "shipment\\3 – Redirection\\" + logs_timestamp_1 + "\\" + logs_timestamp_2
        custom_tmp_dir_3 = Path(read_config('directories', 'logs')) / "shipment" / "3 – Redirection" / logs_timestamp_1 / logs_timestamp_2
        custom_filename = head.split(';')[1] + ".tmp"
        custom_filepath = os.path.join(custom_tmp_dir_3, custom_filename)
        os.makedirs(custom_tmp_dir_3, exist_ok=True)
        with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
            tmp_file.write(dump.dump_all(response).decode("utf-8"))
        if read_config('SMTP', 'smtp_toggle') == "on":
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
                server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                server.starttls()
                server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                #server.login(EMAIL_ADDRESS)
                server.sendmail(EMAIL_ADDRESS, recipients, msg.as_string())
                server.quit()
                print("✅ Email sent successfully")
            except Exception as e:
                print(f"❌ Error sending email: {e}")
    elif int(str(response.status_code)[:1]) == 4:
        #parent_directory_1 = Path(read_config('directories', 'logs') + "shipment\\4 – Client error")
        parent_directory_1 = Path(read_config('directories', 'logs')) / "shipment" / "4 – Client error"
        folder_path_1 = parent_directory_1 / logs_timestamp_1
        folder_path_1.mkdir(parents=True, exist_ok=True)
        #parent_directory_2 = Path(read_config('directories', 'logs') + "shipment\\4 – Client error\\" + logs_timestamp_1)
        parent_directory_2 = Path(read_config('directories', 'logs')) / "shipment" / "4 – Client error" / logs_timestamp_1
        folder_path_2 = parent_directory_2 / logs_timestamp_2
        folder_path_2.mkdir(parents=True, exist_ok=True)
        #custom_tmp_dir_4 = read_config('directories', 'logs') + "shipment\\4 – Client error\\" + logs_timestamp_1 + "\\" + logs_timestamp_2
        custom_tmp_dir_4 = Path(read_config('directories', 'logs')) / "shipment" / "4 – Client error" / logs_timestamp_1 / logs_timestamp_2
        custom_filename = head.split(';')[1] + ".tmp"
        custom_filepath = os.path.join(custom_tmp_dir_4, custom_filename)
        os.makedirs(custom_tmp_dir_4, exist_ok=True)
        with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
            tmp_file.write(dump.dump_all(response).decode("utf-8"))
        if read_config('SMTP', 'smtp_toggle') == "on":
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
                server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                server.starttls()
                server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                #server.login(EMAIL_ADDRESS)
                server.sendmail(EMAIL_ADDRESS, recipients, msg.as_string())
                server.quit()
                print("✅ Email sent successfully")
            except Exception as e:
                print(f"❌ Error sending email: {e}")
    elif int(str(response.status_code)[:1]) == 5:
        #parent_directory_1 = Path(read_config('directories', 'logs') + "shipment\\5 – Server error")
        parent_directory_1 = Path(read_config('directories', 'logs')) / "shipment" / "5 – Server error"
        folder_path_1 = parent_directory_1 / logs_timestamp_1
        folder_path_1.mkdir(parents=True, exist_ok=True)
        #parent_directory_2 = Path(read_config('directories', 'logs') + "shipment\\5 – Server error\\" + logs_timestamp_1)
        parent_directory_2 = Path(read_config('directories', 'logs')) / "shipment" / "5 – Server error" / logs_timestamp_1
        folder_path_2 = parent_directory_2 / logs_timestamp_2
        folder_path_2.mkdir(parents=True, exist_ok=True)
        #custom_tmp_dir_5 = read_config('directories', 'logs') + "shipment\\5 – Server error\\" + logs_timestamp_1 + "\\" + logs_timestamp_2
        custom_tmp_dir_5 = Path(read_config('directories', 'logs')) / "shipment" / "5 – Server error" / logs_timestamp_1 / logs_timestamp_2
        custom_filename = head.split(';')[1] + ".tmp"
        custom_filepath = os.path.join(custom_tmp_dir_5, custom_filename)
        os.makedirs(custom_tmp_dir_5, exist_ok=True)
        with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
            tmp_file.write(dump.dump_all(response).decode("utf-8"))
        if read_config('SMTP', 'smtp_toggle') == "on":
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
                server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                server.starttls()
                server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                #server.login(EMAIL_ADDRESS)
                server.sendmail(EMAIL_ADDRESS, recipients, msg.as_string())
                server.quit()
                print("✅ Email sent successfully")
            except Exception as e:
                print(f"❌ Error sending email: {e}")

    time.sleep(1)

    x=x+1

print("\n\n\n\n")
source_dir = read_config('directories', 'pulls')
destination_dir = read_config('directories', 'archiv')
for csv_file in pulls:
    source_path = os.path.join(source_dir, csv_file)
    destination_path = os.path.join(destination_dir, csv_file)
    shutil.move(source_path, destination_path)
    print(f'Moved: {csv_file}')

print("\n\n\n\n")
print("Bestellungen im Gange wurden versendet")
print("\n\n\n\n")