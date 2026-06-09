# -*- coding: utf-8 -*-

import requests
import re
import json
import time
import sys
import numpy as np
import math
import os
import tempfile
import configparser
from datetime import datetime
#import datetime
import csv

from requests_toolbelt.utils import dump

import smtplib
from email.mime.text import MIMEText
from email.mime.multipart import MIMEMultipart




# smtplib

SMTP_SERVER = "smtp.gmail.com"
SMTP_PORT = 587

EMAIL_ADDRESS = "kai.ederer02@gmail.com"
EMAIL_PASSWORD = "ugir lojm igqf ouqb"




## iterate and list folder
def list_folder():
    directory = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/pulls/test_Archiv/"
    pulls = []
    for name in os.listdir(directory):
        if name == "Archiv" or name == "test_Archiv" or name == "2025_03":
            continue
        else:
            with open(os.path.join(directory, name)) as f:
                pulls.append(name)
    return pulls

## read csv
def read_csv(file_name):
    filename = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/pulls/test_Archiv/" + file_name
    fields = []
    rows = []
    with open(filename, 'r') as csvfile:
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
    config.read('Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/config.ini')
    value = config.get(section, key)
    return value

## write config
def write_config(section, key, value):
    config = configparser.ConfigParser()
    config.read('Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/config.ini') #config.read('config.ini')
    config.set(section, key, value)
    with open('Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/config.ini', 'w') as configfile:
        config.write(configfile)

## get TotalCount
def getTotalCount(status):
    query = {"statuses": status}
    response = requests.get(host + "v2/orders?apikey=" + apikey, params=query)
    print("\n")
    print("GET orders_NEW_totalCount Response: " + str(response.status_code))
    if status == 'NEW':
        if int(str(response.status_code)[:1]) == 3:
            custom_tmp_dir_3 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/new/3 – Redirection"
            custom_filename = "_NEW_list-" + str(datetime.today()) + ".tmp"
            custom_filepath = os.path.join(custom_tmp_dir_3, custom_filename)
            os.makedirs(custom_tmp_dir_3, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            subject = "TEST CE_New – Client Error on _NEW_list-" + str(datetime.today())
            body = dump.dump_all(response).decode("utf-8")
            msg = MIMEMultipart()
            msg["From"] = EMAIL_ADDRESS
            msg["To"] = to_email
            msg["Subject"] = subject
            msg.attach(MIMEText(body, "plain"))
            try:
                server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                server.starttls()
                server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                server.quit()
                print("✅ Email sent successfully")
            except Exception as e:
                print(f"❌ Error sending email: {e}")
            return "exception"
        elif int(str(response.status_code)[:1]) == 4:
            custom_tmp_dir_4 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/new/4 – Client error"
            custom_filename = "_NEW_list-" + str(datetime.today()) + ".tmp"
            custom_filepath = os.path.join(custom_tmp_dir_4, custom_filename)
            os.makedirs(custom_tmp_dir_4, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            subject = "TEST CE_New – Client Error on _NEW_list-" + str(datetime.today())
            body = dump.dump_all(response).decode("utf-8")
            msg = MIMEMultipart()
            msg["From"] = EMAIL_ADDRESS
            msg["To"] = to_email
            msg["Subject"] = subject
            msg.attach(MIMEText(body, "plain"))
            try:
                server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                server.starttls()
                server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                server.quit()
                print("✅ Email sent successfully")
            except Exception as e:
                print(f"❌ Error sending email: {e}")
            return "exception"
        elif int(str(response.status_code)[:1]) == 5:
            custom_tmp_dir_5 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/new/5 – Server error"
            custom_filename = "_NEW_list-" + str(datetime.today()) + ".tmp"
            custom_filepath = os.path.join(custom_tmp_dir_5, custom_filename)
            os.makedirs(custom_tmp_dir_5, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            subject = "TEST CE_New – Client Error on _NEW_list-" + str(datetime.today())
            body = dump.dump_all(response).decode("utf-8")
            msg = MIMEMultipart()
            msg["From"] = EMAIL_ADDRESS
            msg["To"] = to_email
            msg["Subject"] = subject
            msg.attach(MIMEText(body, "plain"))
            try:
                server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                server.starttls()
                server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                server.quit()
                print("✅ Email sent successfully")
            except Exception as e:
                print(f"❌ Error sending email: {e}")
            return "exception"
    return response.json()

## Anfrage an Merchant Server. Ruft Orders basierend auf den verfügbaren Filtern ab (IN_PROGRESS / SHIPPED / IN_BACKORDER / MANCO / CANCELED / IN_COMBI / CLOSED / NEW / RETURNED / REQUIRES_CORRECTION / AWAITING_PAYMENT)
def getOrders(status, p):
    query = {"statuses": status}
    response = requests.get(host + "v2/orders?page=" + str(p) + "&apikey=" + apikey, params=query)
    print("\n")
    print("GET orders_NEW_list Response:       " + str(response.status_code))
    if status == 'NEW':
        if int(str(response.status_code)[:1]) == 3:
            custom_tmp_dir_3 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/new/3 – Redirection"
            custom_filename = "_NEW_list-" + str(datetime.today()) + ".tmp"
            custom_filepath = os.path.join(custom_tmp_dir_3, custom_filename)
            os.makedirs(custom_tmp_dir_3, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            subject = "TEST CE_New – Client Error on _NEW_list-" + str(datetime.today())
            body = dump.dump_all(response).decode("utf-8")
            msg = MIMEMultipart()
            msg["From"] = EMAIL_ADDRESS
            msg["To"] = to_email
            msg["Subject"] = subject
            msg.attach(MIMEText(body, "plain"))
            try:
                server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                server.starttls()
                server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                server.quit()
                print("✅ Email sent successfully")
            except Exception as e:
                print(f"❌ Error sending email: {e}")
            return "exception"
        elif int(str(response.status_code)[:1]) == 4:
            custom_tmp_dir_4 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/new/4 – Client error"
            custom_filename = "_NEW_list-" + str(datetime.today()) + ".tmp"
            custom_filepath = os.path.join(custom_tmp_dir_4, custom_filename)
            os.makedirs(custom_tmp_dir_4, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            subject = "TEST CE_New – Client Error on _NEW_list-" + str(datetime.today())
            body = dump.dump_all(response).decode("utf-8")
            msg = MIMEMultipart()
            msg["From"] = EMAIL_ADDRESS
            msg["To"] = to_email
            msg["Subject"] = subject
            msg.attach(MIMEText(body, "plain"))
            try:
                server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                server.starttls()
                server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                server.quit()
                print("✅ Email sent successfully")
            except Exception as e:
                print(f"❌ Error sending email: {e}")
            return "exception"
        elif int(str(response.status_code)[:1]) == 5:
            custom_tmp_dir_5 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/new/5 – Server error"
            custom_filename = "_NEW_list-" + str(datetime.today()) + ".tmp"
            custom_filepath = os.path.join(custom_tmp_dir_5, custom_filename)
            os.makedirs(custom_tmp_dir_5, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            subject = "TEST CE_New – Client Error on _NEW_list-" + str(datetime.today())
            body = dump.dump_all(response).decode("utf-8")
            msg = MIMEMultipart()
            msg["From"] = EMAIL_ADDRESS
            msg["To"] = to_email
            msg["Subject"] = subject
            msg.attach(MIMEText(body, "plain"))
            try:
                server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                server.starttls()
                server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                server.quit()
                print("✅ Email sent successfully")
            except Exception as e:
                print(f"❌ Error sending email: {e}")
            return "exception"
    return response.json()

## list first level values
def getOrderValues(data, target_key):
    values = []
    for key, value in data.items():
        if isinstance(value, dict):
            if target_key in value:
                values.append(value[target_key])
        elif isinstance(value, list):
            for item in value:
                if isinstance(item, dict) and target_key in item:
                    values.append(item[target_key])
    return values

## list values in lines
def getLinesValues(data, key):
    values = []
    for content in data.get("Content", []):
        for line in content.get("Lines", []):
            if key in line:
                values.append(line[key])
    return values

## list oderLines
def get_orderLines(data):
    order_counts = []
    for order in data["Content"]:
        count = 0
        for line in order.get("Lines", []):
            if "MerchantProductNo" in line:
                count += 1
        order_counts.append(count)
    return order_counts

## list nested values
def extract_nestedValues(data, nest, target_key):
    values = [order[nest][target_key] for order in data['Content']]
    return values

## return lists without None
def turnNoneToEmpty(dataset):
    for x in range(len(dataset)):
        if dataset[x] == None:
            dataset[x] = ""
    return dataset




# logs recipient
to_email = read_config('email_notification', 'recipient')

# CE_REST
host = read_config('CE_REST', 'host')
apikey = read_config('CE_REST', 'apikey')




check = False
while check == False:

    print("\n\n")

    eingabe = input("Options:\n\n1 - Test Order\n2 - Acknowledgement\n3 - Shipment\nQ - Beenden\n\nEingabe: ")

    if eingabe == "2":

        print("\n")

        totalCount = getTotalCount("NEW")["TotalCount"]
        if totalCount == "exception":
            print("\nAnfrage an neuen Bestellungen fehlgeschlagen")
            continue
        elif (totalCount % 100) > 0:
            pages = (totalCount // 100) + 1
        else:
            pages = totalCount // 100
        w, h = 1, pages
        newOrders = [[0 for x in range(w)] for y in range(h)]
        for x in range (pages):
            newOrders[x][0] = getOrders("NEW", x+1)
            if newOrders[0][0] == "exception":
                print("\nAnfrage an neuen Bestellungen fehlgeschlagen")
                continue
        newOrderIDs = []
        nO_OrderLines = []
        for x in range (pages):
            newOrderIDs = newOrderIDs + getOrderValues(newOrders[x][0], "Id")
            nO_OrderLines = nO_OrderLines + get_orderLines(newOrders[x][0])
        newOrderIDs = turnNoneToEmpty(newOrderIDs)
        nO_OrderLines = turnNoneToEmpty(nO_OrderLines)
        
        print("\n")

        ## check for new orders
        if newOrderIDs == []:
            print("\nKeine neuen Bestellungen")
            continue

        ## Setzt das Acknowledgement aller neuen Order. Der Status wird auf 'IN_PROGRESS' gesetzt und die Merchant Order Number wird vergeben
        #bestellNummer = int(input("Merchant order no. (Bestellnummer): "))
        bestellNummer = int(read_config('imports', 'merchant_order_no')[2:])
        #print("\n")
        catch_409 = False
        requests_check = True
        while requests_check == True:
            takenMONs = []
            y=0
            z=0
            for x in range(len(newOrderIDs)):
                query = {"MerchantOrderNo": "O-" + str(bestellNummer), "OrderId": newOrderIDs[x]}
                response = requests.post(host + 'v2/orders/acknowledge?apikey=' + apikey, json=query)
                print("\n")
                print(response.json())
                if int(str(response.status_code)[:1]) == 3:
                    custom_tmp_dir_3 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/acknowledgement/3 – Redirection"
                    custom_filename = str(newOrderIDs[x]) + ".tmp"
                    custom_filepath = os.path.join(custom_tmp_dir_3, custom_filename)
                    os.makedirs(custom_tmp_dir_3, exist_ok=True)
                    with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                        tmp_file.write(dump.dump_all(response).decode("utf-8"))
                    subject = "TEST CE_Acknowledgment – Redirection on Order-ID " + str(newOrderIDs[x])
                    body = dump.dump_all(response).decode("utf-8")
                    msg = MIMEMultipart()
                    msg["From"] = EMAIL_ADDRESS
                    msg["To"] = to_email
                    msg["Subject"] = subject
                    msg.attach(MIMEText(body, "plain"))
                    try:
                        server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                        server.starttls()
                        server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                        server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                        server.quit()
                        print("✅ Email sent successfully")
                    except Exception as e:
                        print(f"❌ Error sending email: {e}")
                elif int(str(response.status_code)[:1]) == 4:
                    custom_tmp_dir_4 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/acknowledgement/4 – Client error"
                    custom_filename = str(newOrderIDs[x]) + ".tmp"
                    custom_filepath = os.path.join(custom_tmp_dir_4, custom_filename)
                    os.makedirs(custom_tmp_dir_4, exist_ok=True)
                    with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                        tmp_file.write(dump.dump_all(response).decode("utf-8"))
                    subject = "TEST CE_Acknowledgment – Client Error on Order-ID " + str(newOrderIDs[x])
                    body = dump.dump_all(response).decode("utf-8")
                    msg = MIMEMultipart()
                    msg["From"] = EMAIL_ADDRESS
                    msg["To"] = to_email
                    msg["Subject"] = subject
                    msg.attach(MIMEText(body, "plain"))
                    try:
                        server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                        server.starttls()
                        server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                        server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                        server.quit()
                        print("✅ Email sent successfully")
                    except Exception as e:
                        print(f"❌ Error sending email: {e}")
                    if response.json()["Message"] == "An order with the specified reference O-" + str(bestellNummer) + " already exists":
                        catch_409 = True
                        takenMONs.append("O-" + str(bestellNummer))
                        y=y+nO_OrderLines[x]
                elif int(str(response.status_code)[:1]) == 5:
                    custom_tmp_dir_5 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/acknowledgement/5 – Server error"
                    custom_filename = str(newOrderIDs[x]) + ".tmp"
                    custom_filepath = os.path.join(custom_tmp_dir_5, custom_filename)
                    os.makedirs(custom_tmp_dir_5, exist_ok=True)
                    with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                        tmp_file.write(dump.dump_all(response).decode("utf-8"))
                    subject = "TEST CE_Acknowledgment – Server Error on Order-ID " + str(newOrderIDs[x])
                    body = dump.dump_all(response).decode("utf-8")
                    msg = MIMEMultipart()
                    msg["From"] = EMAIL_ADDRESS
                    msg["To"] = to_email
                    msg["Subject"] = subject
                    msg.attach(MIMEText(body, "plain"))
                    try:
                        server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                        server.starttls()
                        server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                        server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                        server.quit()
                        print("✅ Email sent successfully")
                    except Exception as e:
                        print(f"❌ Error sending email: {e}")
                else:
                    if z == 0:
                        custom_tmp_dir = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/imports"
                        nO_GlobalChannelNames = []
                        nO_ChannelOrderNos = []
                        nO_ChannelNames = []
                        nO_CreatedAts = []
                        nO_OrderDates = []
                        nO_TotalInclVats = []
                        nO_PaymentMethods = []
                        nO_PaymentReferenceNos = []
                        nO_ShippingCosts = []
                        nO_seCompanyNames = []
                        nO_seTitle = []
                        nO_seFirstNames = []
                        nO_seLastNames = []
                        nO_seStreetNames = []
                        nO_seHouseNrs = []
                        nO_seZipCodes = []
                        nO_seCities = []
                        nO_seCountryIsos = []
                        nO_seHouseNrAdditions = []
                        nO_Phones = []
                        nO_Emails = []
                        nO_shCompanyNames = []
                        nO_shTitle = []
                        nO_shFirstNames = []
                        nO_shLastNames = []
                        nO_shStreetNames = []
                        nO_shHouseNrs = []
                        nO_shZipCodes = []
                        nO_shCities = []
                        nO_shCountryIsos = []
                        nO_shHouseNrAdditions = []
                        #nO_OrderLines = []
                        nO_MerchantProductNos = []
                        nO_GTINs = []
                        nO_OrderLineIDs = []
                        nO_UnitPrices = []
                        nO_Quantities = []
                        nO_Descriptions = []
                        for i in range (pages):
                            nO_GlobalChannelNames = nO_GlobalChannelNames + getOrderValues(newOrders[i][0], "GlobalChannelName")
                            nO_ChannelOrderNos = nO_ChannelOrderNos + getOrderValues(newOrders[i][0], "ChannelOrderNo")
                            nO_ChannelNames = nO_ChannelNames + getOrderValues(newOrders[i][0], "ChannelName")
                            nO_CreatedAts = nO_CreatedAts + getOrderValues(newOrders[i][0], "CreatedAt")
                            nO_OrderDates = nO_OrderDates + getOrderValues(newOrders[i][0], "OrderDate")
                            nO_TotalInclVats = nO_TotalInclVats + getOrderValues(newOrders[i][0], "TotalInclVat")
                            nO_PaymentMethods = nO_PaymentMethods + getOrderValues(newOrders[i][0], "PaymentMethod")
                            nO_PaymentReferenceNos = nO_PaymentReferenceNos + getOrderValues(newOrders[i][0], "PaymentReferenceNo")
                            nO_ShippingCosts = nO_ShippingCosts + getOrderValues(newOrders[i][0], "ShippingCostsInclVat")
                            nO_seCompanyNames = nO_seCompanyNames + extract_nestedValues(newOrders[i][0], "BillingAddress", "CompanyName")
                            nO_seTitle = nO_seTitle + extract_nestedValues(newOrders[i][0], "BillingAddress", "Gender")
                            nO_seFirstNames = nO_seFirstNames + extract_nestedValues(newOrders[i][0], "BillingAddress", "FirstName")
                            nO_seLastNames = nO_seLastNames + extract_nestedValues(newOrders[i][0], "BillingAddress", "LastName")
                            nO_seStreetNames = nO_seStreetNames + extract_nestedValues(newOrders[i][0], "BillingAddress", "StreetName")
                            nO_seHouseNrs = nO_seHouseNrs + extract_nestedValues(newOrders[i][0], "BillingAddress", "HouseNr")
                            nO_seZipCodes = nO_seZipCodes + extract_nestedValues(newOrders[i][0], "BillingAddress", "ZipCode")
                            nO_seCities = nO_seCities + extract_nestedValues(newOrders[i][0], "BillingAddress", "City")
                            nO_seCountryIsos = nO_seCountryIsos + extract_nestedValues(newOrders[i][0], "BillingAddress", "CountryIso")
                            nO_seHouseNrAdditions = nO_seHouseNrAdditions + extract_nestedValues(newOrders[i][0], "BillingAddress", "HouseNrAddition")
                            nO_Phones = nO_Phones + getOrderValues(newOrders[i][0], "Phone")
                            nO_Emails = nO_Emails + getOrderValues(newOrders[i][0], "Email")
                            nO_shCompanyNames = nO_shCompanyNames + extract_nestedValues(newOrders[i][0], "ShippingAddress", "CompanyName")
                            nO_shTitle = nO_shTitle + extract_nestedValues(newOrders[i][0], "ShippingAddress", "Gender")
                            nO_shFirstNames = nO_shFirstNames + extract_nestedValues(newOrders[i][0], "ShippingAddress", "FirstName")
                            nO_shLastNames = nO_shLastNames + extract_nestedValues(newOrders[i][0], "ShippingAddress", "LastName")
                            nO_shStreetNames = nO_shStreetNames + extract_nestedValues(newOrders[i][0], "ShippingAddress", "StreetName")
                            nO_shHouseNrs = nO_shHouseNrs + extract_nestedValues(newOrders[i][0], "ShippingAddress", "HouseNr")
                            nO_shZipCodes = nO_shZipCodes + extract_nestedValues(newOrders[i][0], "ShippingAddress", "ZipCode")
                            nO_shCities = nO_shCities + extract_nestedValues(newOrders[i][0], "ShippingAddress", "City")
                            nO_shCountryIsos = nO_shCountryIsos + extract_nestedValues(newOrders[i][0], "ShippingAddress", "CountryIso")
                            nO_shHouseNrAdditions = nO_shHouseNrAdditions + extract_nestedValues(newOrders[i][0], "ShippingAddress", "HouseNrAddition")
                            #nO_OrderLines = nO_OrderLines + get_orderLines(newOrders[i][0])
                            nO_MerchantProductNos = nO_MerchantProductNos + getLinesValues(newOrders[i][0], "MerchantProductNo")
                            nO_GTINs = nO_GTINs + getLinesValues(newOrders[i][0], "Gtin")
                            nO_OrderLineIDs = nO_OrderLineIDs + getLinesValues(newOrders[i][0], "Id")
                            nO_UnitPrices = nO_UnitPrices + getLinesValues(newOrders[i][0], "UnitPriceInclVat")
                            nO_Quantities = nO_Quantities + getLinesValues(newOrders[i][0], "Quantity")
                            nO_Descriptions = nO_Descriptions + getLinesValues(newOrders[i][0], "Description")
                        nO_GlobalChannelNames = turnNoneToEmpty(nO_GlobalChannelNames)
                        nO_ChannelOrderNos = turnNoneToEmpty(nO_ChannelOrderNos)
                        nO_ChannelNames = turnNoneToEmpty(nO_ChannelNames)
                        nO_CreatedAts = turnNoneToEmpty(nO_CreatedAts)
                        nO_OrderDates = turnNoneToEmpty(nO_OrderDates)
                        nO_TotalInclVats = turnNoneToEmpty(nO_TotalInclVats)
                        nO_PaymentMethods = turnNoneToEmpty(nO_PaymentMethods)
                        nO_PaymentReferenceNos = turnNoneToEmpty(nO_PaymentReferenceNos)
                        nO_ShippingCosts = turnNoneToEmpty(nO_ShippingCosts)
                        nO_seCompanyNames = turnNoneToEmpty(nO_seCompanyNames)
                        nO_seTitle = turnNoneToEmpty(nO_seTitle)
                        nO_seFirstNames = turnNoneToEmpty(nO_seFirstNames)
                        nO_seLastNames = turnNoneToEmpty(nO_seLastNames)
                        nO_seStreetNames = turnNoneToEmpty(nO_seStreetNames)
                        nO_seHouseNrs = turnNoneToEmpty(nO_seHouseNrs)
                        nO_seZipCodes = turnNoneToEmpty(nO_seZipCodes)
                        nO_seCities = turnNoneToEmpty(nO_seCities)
                        nO_seCountryIsos = turnNoneToEmpty(nO_seCountryIsos)
                        nO_seHouseNrAdditions = turnNoneToEmpty(nO_seHouseNrAdditions)
                        nO_Phones = turnNoneToEmpty(nO_Phones)
                        nO_Emails = turnNoneToEmpty(nO_Emails)
                        nO_shCompanyNames = turnNoneToEmpty(nO_shCompanyNames)
                        nO_shTitle = turnNoneToEmpty(nO_shTitle)
                        nO_shFirstNames = turnNoneToEmpty(nO_shFirstNames)
                        nO_shLastNames = turnNoneToEmpty(nO_shLastNames)
                        nO_shStreetNames = turnNoneToEmpty(nO_shStreetNames)
                        nO_shHouseNrs = turnNoneToEmpty(nO_shHouseNrs)
                        nO_shZipCodes = turnNoneToEmpty(nO_shZipCodes)
                        nO_shCities = turnNoneToEmpty(nO_shCities)
                        nO_shCountryIsos = turnNoneToEmpty(nO_shCountryIsos)
                        nO_shHouseNrAdditions = turnNoneToEmpty(nO_shHouseNrAdditions)
                        #nO_OrderLines = turnNoneToEmpty(nO_OrderLines)
                        nO_MerchantProductNos = turnNoneToEmpty(nO_MerchantProductNos)
                        nO_GTINs = turnNoneToEmpty(nO_GTINs)
                        nO_OrderLineIDs = turnNoneToEmpty(nO_OrderLineIDs)
                        nO_UnitPrices = turnNoneToEmpty(nO_UnitPrices)
                        nO_Quantities = turnNoneToEmpty(nO_Quantities)
                        nO_Descriptions = turnNoneToEmpty(nO_Descriptions)
                        z+1

                    custom_filename = "X.EDP.CE." + str(bestellNummer) + ".tmp"
                    custom_filepath = os.path.join(custom_tmp_dir, custom_filename)
                    os.makedirs(custom_tmp_dir, exist_ok=True)
                    with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                        tmp_file.write("LGN|1|||3.33|||-|||\n")
                        tmp_file.write("SET|1|charset|EKS|\n")
                        tmp_file.write("SET|1|echomode|1|\n")
                        tmp_file.write("SET|1|updatemode|batch|\n")
                        tmp_file.write("SET|1|lockbehavior|wait:15|\n")
                        tmp_file.write("SET|1|fopmode|1|\n")
                        tmp_file.write("SET|1|STOREROWMODE|DELNONE|\n")
                        tmp_file.write("EDI|1|NEW|23:0||||\n")
                        tmp_file.write("SFV|1|0|ytkopfstatus|neu|\n")
                        tmp_file.write("SFV|1|0|such|" + str(nO_GlobalChannelNames[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytodtbid|" + str(nO_ChannelOrderNos[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytodchannelid|O-" + str(bestellNummer) + "|\n")
                        tmp_file.write("SFV|1|0|ytodchannelno|" + str(newOrderIDs[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytodchannelsign|" + str(nO_ChannelNames[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytoddatecreated|" + str(nO_CreatedAts[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytodorderdate|" + str(nO_OrderDates[x]) + "|\n")
                        tmp_file.write("SFV|1|0|yrodtotalamount|" + str(nO_TotalInclVats[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytpmtype|" + str(nO_PaymentMethods[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytpmtransactionid|" + str(nO_PaymentReferenceNos[x]) + "|\n")
                        tmp_file.write("SFV|1|0|yrsmprice|" + str(nO_ShippingCosts[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytsenameextension|" + str(nO_seCompanyNames[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytsetitle|" + str(nO_seTitle[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytsefirstname|" + str(nO_seFirstNames[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytselastname|" + str(nO_seLastNames[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytsename|" + str(nO_seFirstNames[x]) + " " + str(nO_seLastNames[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytsestreetno|" + str(nO_seStreetNames[x]) + " " + str(nO_seHouseNrs[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytsezip|" + str(nO_seZipCodes[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytsecity|" + str(nO_seCities[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytsecountry|" + str(nO_seCountryIsos[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytsestreetexten|" + str(nO_seHouseNrAdditions[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytsephoneprivate|" + str(nO_Phones[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytseemail|" + str(nO_Emails[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytshnameextension|" + str(nO_shCompanyNames[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytshtitle|" + str(nO_shTitle[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytshfirstname|" + str(nO_shFirstNames[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytshlastname|" + str(nO_shLastNames[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytshname|" + str(nO_shFirstNames[x]) + " " + str(nO_shLastNames[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytshstreetno|" + str(nO_shStreetNames[x]) + " " + str(nO_shHouseNrs[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytshzip|" + str(nO_shZipCodes[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytshcity|" + str(nO_shCities[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytshcountry|" + str(nO_shCountryIsos[x]) + "|\n")
                        tmp_file.write("SFV|1|0|ytshstreetexten|" + str(nO_shHouseNrAdditions[x]) + "|\n")
                        tmp_file.write("SFV|1|0|yioditemcount|" + str(nO_OrderLines[x]) + "|\n")
                        for j in range(nO_OrderLines[x]):
                            tmp_file.write("RIN|1||\n")
                            tmp_file.write("SFV|1|#|yttltsku|" + str(nO_MerchantProductNos[y]) + "||1|\n")
                            tmp_file.write("SFV|1|#|yttltean|" + str(nO_GTINs[y]) + "||1|\n")
                            tmp_file.write("SFV|1|#|yttltchannelsku|" + str(nO_OrderLineIDs[y]) + "||1|\n")
                            tmp_file.write("SFV|1|#|yttlttbid|" + str(nO_OrderLineIDs[y]) + "||1|\n")
                            tmp_file.write("SFV|1|#|ytrltitemprice|" + str(nO_UnitPrices[y]) + "||1|\n")
                            tmp_file.write("SFV|1|#|ytiltquantity|" + str(nO_Quantities[y]) + "||1|\n")
                            tmp_file.write("SFV|1|#|yttltbillingtext|" + str(nO_Descriptions[y]) + "||1|\n")
                            y=y+1
                        tmp_file.write("COM|1|\n")
                        tmp_file.write("GTS|1|REF|\n")
                        tmp_file.write("END|\n")

                bestellNummer = bestellNummer + 1
                time.sleep(1)

            print("\n\n")

            if catch_409 == True:
                print("  !    Folgende Bestellnummern sind vergeben:\n")
                for item in takenMONs:
                    print(item)
                print("\n")
                totalCount = getTotalCount("NEW")["TotalCount"]
                if totalCount == "exception":
                    print("\nAnfrage an neuen Bestellungen fehlgeschlagen")
                    continue
                elif (totalCount % 100) > 0:
                    pages = (totalCount // 100) + 1
                else:
                    pages = totalCount // 100
                w, h = 1, pages
                newOrders = [[0 for x in range(w)] for y in range(h)]
                for x in range (pages):
                    newOrders[x][0] = getOrders("NEW", x+1)
                    if newOrders[0][0] == "exception":
                        print("\nAnfrage an neuen Bestellungen fehlgeschlagen")
                        continue
                newOrderIDs = []
                nO_OrderLines = []
                for x in range (pages):
                    newOrderIDs = newOrderIDs + getOrderValues(newOrders[x][0], "Id")
                    nO_OrderLines = nO_OrderLines + get_orderLines(newOrders[x][0])
                newOrderIDs = turnNoneToEmpty(newOrderIDs)
                nO_OrderLines = turnNoneToEmpty(nO_OrderLines)
                print("\n")
                #print("Aktuelle Bestellnummer:           O-" + str(bestellNummer))
                #bestellNummer = int(input("Merchant Order No. (Bestellnummer): "))
                #print("\n")
                catch_409 = False
            else:
                write_config('imports', 'merchant_order_no', 'O-' + str(bestellNummer))
                print("Neue Bestellungen wurden bestätigt und mit der iterierten Bestellnummer versehen")
                break

    ## create test order
    elif eingabe == "1":

        print("\n\n")

        channelOrderNo = int(read_config('test_order', 'channel_order_no'))
        numberOfOrdersCopies = int(input("Number of Order Copies:          "))
        check = False
        while check == False:
            orderLines = input("Order Lines (single / multiple): ")
            if orderLines == "single" or orderLines == "multiple":
                break
            else:
                print("\n ! Ungültige Eingabe\n")

        print("\n")

        for y in range(3):
            if orderLines == "single":
                query = {
                            "NumberOfOrdersCopies": numberOfOrdersCopies,
                            "Order": {
                                "ChannelId": 1,
                                "CurrencyCode": "EUR",
                                "CocNo": "string",
                                "VatNo": "string",
                                "ShippingCostsInclVat": 2147483647,
                                "Email": "string",
                                "Phone": "string",
                                "ChannelOrderNo": "CE-TEST-" + str(channelOrderNo),
                                "CommercialOrderNo": "string",
                                "IsFulfillmentByMarketplace": False,
                                "ChannelShipmentNo": "string",
                                "BillingAddress": {
                                    "Gender": "MALE",
                                    "CompanyName": "string",
                                    "FirstName": "string",
                                    "LastName": "string",
                                    "StreetName": "string",
                                    "HouseNr": "string",
                                    "HouseNrAddition": "string",
                                    "ZipCode": "string",
                                    "City": "string",
                                    "Region": "string",
                                    "CountryIso": "st"
                                },
                                "ShippingAddress": {
                                    "Gender": "MALE",
                                    "CompanyName": "string",
                                    "FirstName": "string",
                                    "LastName": "string",
                                    "StreetName": "string",
                                    "HouseNr": "string",
                                    "HouseNrAddition": "string",
                                    "ZipCode": "string",
                                    "City": "string",
                                    "Region": "string",
                                    "CountryIso": "st"
                                },
                                "PaymentMethod": "string",
                                "ExtraData": [
                                    {
                                        "Key": "string",
                                        "Value": "string"
                                    }
                                ],
                                "Lines": [
                                    {
                                        "MerchantProductNo": "12053",
                                        "Quantity": 4,
                                        "FeeRate": 2147483647,
                                        "FeeFixed": 2147483647,
                                        "IsFulfillmentByMarketplace": False,
                                        "OverrideVatTax": True,
                                        "VatTaxAmount": 2147483647,
                                        "ExpectedDeliveryDate": "2025-02-11T17:50:56.881Z",
                                        "LatestDeliveryDate": "2025-02-11T17:50:56.881Z",
                                        "ExactDeliveryDate": "2025-02-11T17:50:56.881Z",
                                        "ExpectedShipmentDate": "2025-02-11T17:50:56.881Z",
                                        "LatestShipmentDate": "2025-02-11T17:50:56.881Z",
                                        "ExactShipmentDate": "2025-02-11T17:50:56.881Z",
                                        "ExtraData": [
                                            {
                                                "Key": "string",
                                                "Value": "string"
                                            }
                                        ]
                                    }
                                ]
                            }
                        }
            elif orderLines == 'multiple':
                query = {
                            "NumberOfOrdersCopies": numberOfOrdersCopies,
                            "Order": {
                                "ChannelId": 1,
                                "CurrencyCode": "EUR",
                                "CocNo": "string",
                                "VatNo": "string",
                                "ShippingCostsInclVat": 2147483647,
                                "Email": "string",
                                "Phone": "string",
                                "ChannelOrderNo": "CE-TEST-" + str(channelOrderNo),
                                "CommercialOrderNo": "string",
                                "IsFulfillmentByMarketplace": False,
                                "ChannelShipmentNo": "string",
                                "BillingAddress": {
                                    "Gender": "MALE",
                                    "CompanyName": "string",
                                    "FirstName": "string",
                                    "LastName": "string",
                                    "StreetName": "string",
                                    "HouseNr": "string",
                                    "HouseNrAddition": "string",
                                    "ZipCode": "string",
                                    "City": "string",
                                    "Region": "string",
                                    "CountryIso": "st"
                                },
                                "ShippingAddress": {
                                    "Gender": "MALE",
                                    "CompanyName": "string",
                                    "FirstName": "string",
                                    "LastName": "string",
                                    "StreetName": "string",
                                    "HouseNr": "string",
                                    "HouseNrAddition": "string",
                                    "ZipCode": "string",
                                    "City": "string",
                                    "Region": "string",
                                    "CountryIso": "st"
                                },
                                "PaymentMethod": "string",
                                "ExtraData": [
                                    {
                                        "Key": "string",
                                        "Value": "string"
                                    }
                                ],
                                "Lines": [
                                    {
                                        "MerchantProductNo": "12053",
                                        "Quantity": 4,
                                        "FeeRate": 2147483647,
                                        "FeeFixed": 2147483647,
                                        "IsFulfillmentByMarketplace": False,
                                        "OverrideVatTax": True,
                                        "VatTaxAmount": 2147483647,
                                        "ExpectedDeliveryDate": "2025-02-11T17:50:56.881Z",
                                        "LatestDeliveryDate": "2025-02-11T17:50:56.881Z",
                                        "ExactDeliveryDate": "2025-02-11T17:50:56.881Z",
                                        "ExpectedShipmentDate": "2025-02-11T17:50:56.881Z",
                                        "LatestShipmentDate": "2025-02-11T17:50:56.881Z",
                                        "ExactShipmentDate": "2025-02-11T17:50:56.881Z",
                                        "ExtraData": [
                                            {
                                                "Key": "string",
                                                "Value": "string"
                                            }
                                        ]
                                    },
                                    {
                                        "MerchantProductNo": "912423",
                                        "Quantity": 1,
                                        "FeeRate": 2147483647,
                                        "FeeFixed": 2147483647,
                                        "IsFulfillmentByMarketplace": False,
                                        "OverrideVatTax": True,
                                        "VatTaxAmount": 2147483647,
                                        "ExpectedDeliveryDate": "2025-02-11T17:50:56.881Z",
                                        "LatestDeliveryDate": "2025-02-11T17:50:56.881Z",
                                        "ExactDeliveryDate": "2025-02-11T17:50:56.881Z",
                                        "ExpectedShipmentDate": "2025-02-11T17:50:56.881Z",
                                        "LatestShipmentDate": "2025-02-11T17:50:56.881Z",
                                        "ExactShipmentDate": "2025-02-11T17:50:56.881Z",
                                        "ExtraData": [
                                            {
                                                "Key": "string",
                                                "Value": "string"
                                            }
                                        ]
                                    },
                                    {
                                        "MerchantProductNo": "911051",
                                        "Quantity": 2,
                                        "FeeRate": 2147483647,
                                        "FeeFixed": 2147483647,
                                        "IsFulfillmentByMarketplace": False,
                                        "OverrideVatTax": True,
                                        "VatTaxAmount": 2147483647,
                                        "ExpectedDeliveryDate": "2025-02-11T17:50:56.881Z",
                                        "LatestDeliveryDate": "2025-02-11T17:50:56.881Z",
                                        "ExactDeliveryDate": "2025-02-11T17:50:56.881Z",
                                        "ExpectedShipmentDate": "2025-02-11T17:50:56.881Z",
                                        "LatestShipmentDate": "2025-02-11T17:50:56.881Z",
                                        "ExactShipmentDate": "2025-02-11T17:50:56.881Z",
                                        "ExtraData": [
                                            {
                                                "Key": "string",
                                                "Value": "string"
                                            }
                                        ]
                                    }
                                ]
                            }
                        }

            response = requests.post(host + "v2/supportorder?apikey=" + apikey, json=query)
            if response.status_code == 429:
                if y == 0:
                    print("\n")
                    print("Kontingent für API-Aufrufe überschritten! Maximal 3 pro 1 min. zulässig")
                    break
                else:
                    print("\n\n")
                    print("Kontingent für API-Aufrufe überschritten! Maximal 3 pro 1 min. zulässig")
                    break

            print("\n")
            print(response.json())
            channelOrderNo = channelOrderNo + 1
            time.sleep(1)

        write_config('test_order', 'channel_order_no', str(channelOrderNo))

    ## Markiert Bestellungen als vollständig oder teilweise versandt, basierend auf der Bestellzeile und der eingegebenen Menge
    elif eingabe == "3":



        
        
        print("\n\n")
        pulls = list_folder()
        for x in range(len(pulls)):
            head, shipmentLinesTotal, orderPosition = read_csv(pulls[x])
            print("File      – " + pulls[x])
            #print("Kopf      – " + "MSN: " + head.split(';')[1] + "; MON: " + head.split(';')[2] + "; additionalProp3: " + head.split(';')[5] + "; TTN: " + head.split(';')[6] + "; Method: " + head.split(';')[9] + "; CountryCode: " + head.split(';')[10] + "; ShipmentDate: " + head.split(';')[11])            
            try:
                print("Kopf      – " + "MSN: " + head.split(';')[1] + "; MON: " + head.split(';')[2] + "; additionalProp3: " + head.split(';')[5] + "; TTN: " + head.split(';')[6] + "; Method: " + head.split(';')[9] + "; CountryCode: " + head.split(';')[10] + "; ShipmentDate: " + str(datetime.strptime(head.split(';')[11], '%Y-%m-%d').date()))
            except:
                print("Kopf      – " + "MSN: " + head.split(';')[1] + "; MON: " + head.split(';')[2] + "; additionalProp3: " + head.split(';')[5] + "; TTN: " + head.split(';')[6] + "; Method: " + head.split(';')[9] + "; CountryCode: " + head.split(';')[10] + "; ShipmentDate: " + str(datetime.strptime(head.split(';')[11], '%d.%m.%Y').date()))
            for y in range(shipmentLinesTotal):
                print("Position" + str(y+1) + " – MPN: " + orderPosition[y][0].split(';')[1] + "; Quantity: " + orderPosition[y][0].split(';')[2])
            print("\n")
        print("\n")
        input()
        

        '''
        #head, shipmentLinesTotal, orderPosition = read_csv(pulls[50])
        #print(head.split(';')[11] + "T12:00:00.168Z")
        #print(str(datetime.strptime(head.split(';')[11], '%Y-%m-%d').date()) + "T12:00:00.168Z")
        print("\n")
        input()
        '''

        '''
        head, shipmentLinesTotal, orderPosition = read_csv(pulls[0])
        try:
            shipmentDate = str(datetime.strptime(head.split(';')[11], '%Y-%m-%d').date()) + "T12:00:00.168Z"
        except:
            shipmentDate = str(datetime.strptime(head.split(';')[11], '%d.%m.%Y').date()) + "T12:00:00.168Z"
        print(shipmentDate)
        print("\n")
        input()
        '''
        
        


        print("\n")
        
        pulls = list_folder()
        x=0
        while x != len(pulls):
            head, shipmentLinesTotal, orderPosition = read_csv(pulls[x])
            try:
                shipmentDate = str(datetime.strptime(head.split(';')[11], '%Y-%m-%d').date()) + "T12:00:00.168Z"
            except:
                shipmentDate = str(datetime.strptime(head.split(';')[11], '%d.%m.%Y').date()) + "T12:00:00.168Z"
            if shipmentLinesTotal > 1:
                for y in range(shipmentLinesTotal):
                    query = {
                                "MerchantShipmentNo": head.split(';')[1],
                                "MerchantOrderNo": head.split(';')[2],
                                "Lines": [
                                    {
                                        "MerchantProductNo": orderPosition[y][0].split(';')[1],
                                        "ExtraData": {
                                            "additionalProp1": None,
                                            "additionalProp2": None,
                                            "additionalProp3": None
                                        },
                                        "Quantity": orderPosition[y][0].split(';')[2]
                                    }
                                    # request multiple lines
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
                        custom_tmp_dir_3 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/shipment/3 – Redirection"
                        custom_filename = head.split(';')[1] + "_" + orderPosition[y][0].split(';')[1] + ".tmp"
                        custom_filepath = os.path.join(custom_tmp_dir_3, custom_filename)
                        os.makedirs(custom_tmp_dir_3, exist_ok=True)
                        with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                            tmp_file.write(dump.dump_all(response).decode("utf-8"))
                        subject = "TEST CE_Shipment – Redirection on MPN " + orderPosition[y][0].split(';')[1] + "in MSN " + head.split(';')[1]
                        body = dump.dump_all(response).decode("utf-8")
                        msg = MIMEMultipart()
                        msg["From"] = EMAIL_ADDRESS
                        msg["To"] = to_email
                        msg["Subject"] = subject
                        msg.attach(MIMEText(body, "plain"))
                        try:
                            server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                            server.starttls()
                            server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                            server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                            server.quit()
                            print("✅ Email sent successfully")
                        except Exception as e:
                            print(f"❌ Error sending email: {e}")
                    elif int(str(response.status_code)[:1]) == 4:
                        custom_tmp_dir_4 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/shipment/4 – Client error"
                        custom_filename = head.split(';')[1] + "_" + orderPosition[y][0].split(';')[1] + ".tmp"
                        custom_filepath = os.path.join(custom_tmp_dir_4, custom_filename)
                        os.makedirs(custom_tmp_dir_4, exist_ok=True)
                        with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                            tmp_file.write(dump.dump_all(response).decode("utf-8"))
                        subject = "TEST CE_Shipment – Client Error on MPN " + orderPosition[y][0].split(';')[1] + "in MSN " + head.split(';')[1]
                        body = dump.dump_all(response).decode("utf-8")
                        msg = MIMEMultipart()
                        msg["From"] = EMAIL_ADDRESS
                        msg["To"] = to_email
                        msg["Subject"] = subject
                        msg.attach(MIMEText(body, "plain"))
                        try:
                            server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                            server.starttls()
                            server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                            server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                            server.quit()
                            print("✅ Email sent successfully")
                        except Exception as e:
                            print(f"❌ Error sending email: {e}")
                    elif int(str(response.status_code)[:1]) == 5:
                        custom_tmp_dir_5 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/shipment/5 – Server error"
                        custom_filename = head.split(';')[1] + "_" + orderPosition[y][0].split(';')[1] + ".tmp"
                        custom_filepath = os.path.join(custom_tmp_dir_5, custom_filename)
                        os.makedirs(custom_tmp_dir_5, exist_ok=True)
                        with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                            tmp_file.write(dump.dump_all(response).decode("utf-8"))
                        subject = "TEST CE_Shipment – Server Error on MPN " + orderPosition[y][0].split(';')[1] + "in MSN " + head.split(';')[1]
                        body = dump.dump_all(response).decode("utf-8")
                        msg = MIMEMultipart()
                        msg["From"] = EMAIL_ADDRESS
                        msg["To"] = to_email
                        msg["Subject"] = subject
                        msg.attach(MIMEText(body, "plain"))
                        try:
                            server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                            server.starttls()
                            server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                            server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                            server.quit()
                            print("✅ Email sent successfully")
                        except Exception as e:
                            print(f"❌ Error sending email: {e}")

                    time.sleep(2)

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
                                    "Quantity": orderPosition[0][0].split(';')[2]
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
                    custom_tmp_dir_3 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/shipment/3 – Redirection"
                    custom_filename = head.split(';')[1] + ".tmp"
                    custom_filepath = os.path.join(custom_tmp_dir_3, custom_filename)
                    os.makedirs(custom_tmp_dir_3, exist_ok=True)
                    with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                        tmp_file.write(dump.dump_all(response).decode("utf-8"))
                    subject = "TEST CE_Shipment – Redirection on MSN " + head.split(';')[1]
                    body = dump.dump_all(response).decode("utf-8")
                    msg = MIMEMultipart()
                    msg["From"] = EMAIL_ADDRESS
                    msg["To"] = to_email
                    msg["Subject"] = subject
                    msg.attach(MIMEText(body, "plain"))
                    try:
                        server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                        server.starttls()
                        server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                        server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                        server.quit()
                        print("✅ Email sent successfully")
                    except Exception as e:
                        print(f"❌ Error sending email: {e}")
                elif int(str(response.status_code)[:1]) == 4:
                    custom_tmp_dir_4 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/shipment/4 – Client error"
                    custom_filename = head.split(';')[1] + ".tmp"
                    custom_filepath = os.path.join(custom_tmp_dir_4, custom_filename)
                    os.makedirs(custom_tmp_dir_4, exist_ok=True)
                    with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                        tmp_file.write(dump.dump_all(response).decode("utf-8"))
                    subject = "TEST CE_Shipment – Client Error on MSN " + head.split(';')[1]
                    body = dump.dump_all(response).decode("utf-8")
                    msg = MIMEMultipart()
                    msg["From"] = EMAIL_ADDRESS
                    msg["To"] = to_email
                    msg["Subject"] = subject
                    msg.attach(MIMEText(body, "plain"))
                    try:
                        server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                        server.starttls()
                        server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                        server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                        server.quit()
                        print("✅ Email sent successfully")
                    except Exception as e:
                        print(f"❌ Error sending email: {e}")
                elif int(str(response.status_code)[:1]) == 5:
                    custom_tmp_dir_5 = "Z:/Entwicklungsarbeiten/Integration CE_Abas/CE_Abas/logs/shipment/5 – Server error"
                    custom_filename = head.split(';')[1] + ".tmp"
                    custom_filepath = os.path.join(custom_tmp_dir_5, custom_filename)
                    os.makedirs(custom_tmp_dir_5, exist_ok=True)
                    with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                        tmp_file.write(dump.dump_all(response).decode("utf-8"))
                    subject = "TEST CE_Shipment – Server Error on MSN " + head.split(';')[1]
                    body = dump.dump_all(response).decode("utf-8")
                    msg = MIMEMultipart()
                    msg["From"] = EMAIL_ADDRESS
                    msg["To"] = to_email
                    msg["Subject"] = subject
                    msg.attach(MIMEText(body, "plain"))
                    try:
                        server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
                        server.starttls()
                        server.login(EMAIL_ADDRESS, EMAIL_PASSWORD)
                        server.sendmail(EMAIL_ADDRESS, to_email, msg.as_string())
                        server.quit()
                        print("✅ Email sent successfully")
                    except Exception as e:
                        print(f"❌ Error sending email: {e}")

                time.sleep(2)

            x=x+1
        
        print("\n")
        print("\n")
        print("\n")
        print("Bestellungen im Gange wurden versendet")
        print("\n\n\n\n")

    elif eingabe == "Q":
        sys.exit()

    else:
        print("\n\n")
        print("  !    Eingabe ungültig")
        print("\n\n")