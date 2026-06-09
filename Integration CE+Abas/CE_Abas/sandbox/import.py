# -*- coding: utf-8 -*-

import requests
import time
import sys
import os
from configobj import ConfigObj
from pathlib import Path
#from crontab import CronTab
from datetime import datetime

from requests_toolbelt.utils import dump

import smtplib
#from smtplib import SMTPException

from email.mime.text import MIMEText
from email.mime.multipart import MIMEMultipart




## read config
def read_config(section, key):
    config = ConfigObj(os.path.realpath(sys.argv[0]).replace("import.py", "config.ini"))
    config[section] = config.get(section, {})
    value = config[section][key]
    return value

## write config
def write_config(section, key, value):
    config = ConfigObj(os.path.realpath(sys.argv[0]).replace("import.py", "config.ini"))
    config[section] = config.get(section, {})
    config[section][key] = value
    config.write()

## get total count
def getTotalCount(status):

    query = {"statuses": status}

    retries = int(read_config('request_handling', 'retries'))
    timeout = float(read_config('request_handling', 'timeout_request')), float(read_config('request_handling', 'timeout_response'))
    attempts = []
    for attempt in range(1, retries + 1):
        try:
            response = requests.get(host + "orders?apikey=" + apikey, params=query, timeout=timeout)
            break
        except (requests.ConnectionError, requests.Timeout) as e:
            print(f"! Attempt {attempt} failed on New Orders: \n" + str({e}) + "\n")
            attempts.append("Attempt " + str(attempt) + ":\n")
            attempts.append(str({e}) + "\n\n")
            if attempt < retries:
                time.sleep(1)
            else:
                print("\n\n! All attempts failed")
                parent_directory_1 = Path(read_config('directories', 'logs_import')) / "new" / "Connection and Timeouts"
                folder_path_1 = parent_directory_1 / logs_timestamp_1
                folder_path_1.mkdir(parents=True, exist_ok=True)
                parent_directory_2 = Path(read_config('directories', 'logs_import')) / "new" / "Connection and Timeouts" / logs_timestamp_1
                folder_path_2 = parent_directory_2 / logs_timestamp_2
                folder_path_2.mkdir(parents=True, exist_ok=True)
                custom_tmp_dir_6 = Path(read_config('directories', 'logs_import')) / "new" / "Connection and Timeouts" / logs_timestamp_1 / logs_timestamp_2
                custom_filename = "failed_connection_or_timeout.tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_6, custom_filename))
                os.makedirs(custom_tmp_dir_6, exist_ok=True)
                with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                    for i in range(0, len(attempts), 2):
                        tmp_file.write(str(attempts[i]))
                        tmp_file.write(str(attempts[i+1]))
                if read_config('SMTP', 'toggle') == "on":
                    subject = "Failed Connection or Timeout on New Orders at " + logs_timestamp_1 + "_" + logs_timestamp_2.replace(';', ':')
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
                print("\n\n\n\n")
                write_config('import', 'merchant_order_no', 'O-' + str(bestellNummer))
                sys.exit() ## ##
        except (requests.exceptions.MissingSchema, requests.exceptions.InvalidURL) as e:
            print(f"! Invalid or missing URL (host) on New Orders: \n" + str({e}))
            parent_directory_1 = Path(read_config('directories', 'logs_import')) / "new" / "Invalid or missing URL (host)"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs_import')) / "new" / "Invalid or missing URL (host)" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_7 = Path(read_config('directories', 'logs_import')) / "new" / "Invalid or missing URL (host)" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = "invalid_or_missing_URL(host).tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_7, custom_filename))
            os.makedirs(custom_tmp_dir_7, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(str({e}))
            if read_config('SMTP', 'toggle') == "on":
                subject = "Invalid or missing URL (host) on New Orders at " + logs_timestamp_1 + "_" + logs_timestamp_2.replace(';', ':')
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
            print("\n\n\n\n")
            write_config('import', 'merchant_order_no', 'O-' + str(bestellNummer))
            sys.exit() ## ##

    print("GET orders_NEW_totalCount Response: " + str(response.status_code))

    if status == 'NEW':
        if int(str(response.status_code)[:1]) == 3:
            parent_directory_1 = Path(read_config('directories', 'logs_import')) / "new" / "3 – Redirection"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs_import')) / "new" / "3 – Redirection" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_3 = Path(read_config('directories', 'logs_import')) / "new" / "3 – Redirection" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = "_NEW_totalCount–" + str(datetime.today()).replace(':', ';')[0:19] + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_3, custom_filename))
            os.makedirs(custom_tmp_dir_3, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            if read_config('SMTP', 'toggle') == "on":
                subject = "CE_New – Redirection on _NEW_totalCount–" + str(datetime.today()).replace(':', ';')[0:19]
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
            #return "exception"
        elif int(str(response.status_code)[:1]) == 4:
            parent_directory_1 = Path(read_config('directories', 'logs_import')) / "new" / "4 – Client error"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs_import')) / "new" / "4 – Client error" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_4 = Path(read_config('directories', 'logs_import')) / "new" / "4 – Client error" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = "_NEW_totalCount–" + str(datetime.today()).replace(':', ';')[0:19] + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_4, custom_filename))
            os.makedirs(custom_tmp_dir_4, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            if read_config('SMTP', 'toggle') == "on":
                subject = "CE_New – Client error on _NEW_totalCount–" + str(datetime.today()).replace(':', ';')[0:19]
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
            return "exception"
        elif int(str(response.status_code)[:1]) == 5:
            parent_directory_1 = Path(read_config('directories', 'logs_import')) / "new" / "5 – Server error"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs_import')) / "new" / "5 – Server error" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_5 = Path(read_config('directories', 'logs_import')) / "new" / "5 – Server error" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = "_NEW_totalCount–" + str(datetime.today()).replace(':', ';')[0:19] + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_5, custom_filename))
            os.makedirs(custom_tmp_dir_5, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            if read_config('SMTP', 'toggle') == "on":
                subject = "CE_New – Server error on _NEW_totalCount–" + str(datetime.today()).replace(':', ';')[0:19]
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
            return "exception"
    return response.json()

## Anfrage an Merchant Server. Ruft Orders basierend auf den verfügbaren Filtern ab (IN_PROGRESS / SHIPPED / IN_BACKORDER / MANCO / CANCELED / IN_COMBI / CLOSED / NEW / RETURNED / REQUIRES_CORRECTION / AWAITING_PAYMENT)
def getOrders(status, p):

    query = {"statuses": status}

    retries = int(read_config('request_handling', 'retries'))
    timeout = float(read_config('request_handling', 'timeout_request')), float(read_config('request_handling', 'timeout_response'))
    attempts = []
    for attempt in range(1, retries + 1):
        try:
            response = requests.get(host + "orders?page=" + str(p) + "&apikey=" + apikey, params=query, timeout=timeout)
            break
        except (requests.ConnectionError, requests.Timeout) as e:
            print(f"! Attempt {attempt} failed on New Orders: \n" + str({e}) + "\n")
            attempts.append("Attempt " + str(attempt) + ":\n")
            attempts.append(str({e}) + "\n\n")
            if attempt < retries:
                time.sleep(1)
            else:
                print("\n\n! All attempts failed")
                parent_directory_1 = Path(read_config('directories', 'logs_import')) / "new" / "Connection and Timeouts"
                folder_path_1 = parent_directory_1 / logs_timestamp_1
                folder_path_1.mkdir(parents=True, exist_ok=True)
                parent_directory_2 = Path(read_config('directories', 'logs_import')) / "new" / "Connection and Timeouts" / logs_timestamp_1
                folder_path_2 = parent_directory_2 / logs_timestamp_2
                folder_path_2.mkdir(parents=True, exist_ok=True)
                custom_tmp_dir_6 = Path(read_config('directories', 'logs_import')) / "new" / "Connection and Timeouts" / logs_timestamp_1 / logs_timestamp_2
                custom_filename = "failed_connection_or_timeout.tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_6, custom_filename))
                os.makedirs(custom_tmp_dir_6, exist_ok=True)
                with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                    for i in range(0, len(attempts), 2):
                        tmp_file.write(str(attempts[i]))
                        tmp_file.write(str(attempts[i+1]))
                if read_config('SMTP', 'toggle') == "on":
                    subject = "Failed Connection or Timeout on New Orders at " + logs_timestamp_1 + "_" + logs_timestamp_2.replace(';', ':')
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
                print("\n\n\n\n")
                write_config('import', 'merchant_order_no', 'O-' + str(bestellNummer))
                sys.exit() ## ##
        except (requests.exceptions.MissingSchema, requests.exceptions.InvalidURL) as e:
            print(f"! Invalid or missing URL (host) on New Orders: \n" + str({e}))
            parent_directory_1 = Path(read_config('directories', 'logs_import')) / "new" / "Invalid or missing URL (host)"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs_import')) / "new" / "Invalid or missing URL (host)" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_7 = Path(read_config('directories', 'logs_import')) / "new" / "Invalid or missing URL (host)" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = "invalid_or_missing_URL(host).tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_7, custom_filename))
            os.makedirs(custom_tmp_dir_7, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(str({e}))
            if read_config('SMTP', 'toggle') == "on":
                subject = "Invalid or missing URL (host) on New Orders at " + logs_timestamp_1 + "_" + logs_timestamp_2.replace(';', ':')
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
            print("\n\n\n\n")
            write_config('import', 'merchant_order_no', 'O-' + str(bestellNummer))
            sys.exit() ## ##

    print("GET orders_NEW_list Response:       " + str(response.status_code))

    if status == 'NEW':
        if int(str(response.status_code)[:1]) == 3:
            parent_directory_1 = Path(read_config('directories', 'logs_import')) / "new" / "3 – Redirection"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs_import')) / "new" / "3 – Redirection" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_3 = Path(read_config('directories', 'logs_import')) / "new" / "3 – Redirection" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = "_NEW_list–" + str(datetime.today()).replace(':', ';')[0:19] + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_3, custom_filename))
            os.makedirs(custom_tmp_dir_3, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            if read_config('SMTP', 'toggle') == "on":
                subject = "CE_New – Redirection on _NEW_list–" + str(datetime.today()).replace(':', ';')[0:19]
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
            #return "exception"
        elif int(str(response.status_code)[:1]) == 4:
            parent_directory_1 = Path(read_config('directories', 'logs_import')) / "new" / "4 – Client error"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs_import')) / "new" / "4 – Client error" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_4 = Path(read_config('directories', 'logs_import')) / "new" / "4 – Client error" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = "_NEW_list–" + str(datetime.today()).replace(':', ';')[0:19] + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_4, custom_filename))
            os.makedirs(custom_tmp_dir_4, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            if read_config('SMTP', 'toggle') == "on":
                subject = "CE_New – Client error on _NEW_list–" + str(datetime.today()).replace(':', ';')[0:19]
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
            return "exception"
        elif int(str(response.status_code)[:1]) == 5:
            parent_directory_1 = Path(read_config('directories', 'logs_import')) / "new" / "5 – Server error"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs_import')) / "new" / "5 – Server error" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_5 = Path(read_config('directories', 'logs_import')) / "new" / "5 – Server error" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = "_NEW_list–" + str(datetime.today()).replace(':', ';')[0:19] + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_5, custom_filename))
            os.makedirs(custom_tmp_dir_5, exist_ok=True)
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            if read_config('SMTP', 'toggle') == "on":
                subject = "CE_New – Server error on _NEW_list–" + str(datetime.today()).replace(':', ';')[0:19]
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




# CE-REST
host = read_config('CE_REST', 'host')
apikey = read_config('CE_REST', 'apikey')

# SMTP
SMTP_SERVER = read_config('SMTP', 'smtp_server')
SMTP_PORT = int(read_config('SMTP', 'smtp_port'))
EMAIL_ADDRESS = read_config('SMTP', 'sender_email')
EMAIL_PASSWORD = read_config('SMTP', 'sender_password')
to_email = read_config('SMTP', 'recipient_import')
cc_email = read_config('SMTP', 'cc_import')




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




logs_timestamp_1 = datetime.today().strftime('%d.%m.%Y')
logs_timestamp_2 = datetime.now().strftime("%H:%M:%S").replace(':', ';')[0:5]




#print("\n")

bestellNummer = int(read_config('import', 'merchant_order_no')[2:])

totalCount = getTotalCount("NEW")["TotalCount"]
if totalCount == "exception":
    print("\n\n\n\n! Anfrage an neuen Bestellungen fehlgeschlagen")
    print("\n\n\n\n")
    sys.exit() ## ##
elif (totalCount % 100) > 0:
    pages = (totalCount // 100) + 1
else:
    pages = totalCount // 100
w, h = 1, pages
newOrders = [[0 for x in range(w)] for y in range(h)]
for x in range(pages):
    newOrders[x][0] = getOrders("NEW", x+1)
    if newOrders[0][0] == "exception":
        print("\n\n\n\n! Anfrage an neuen Bestellungen fehlgeschlagen")
        print("\n\n\n\n")
        sys.exit() ## ##
newOrderIDs = []
nO_OrderLines = []
for x in range(pages):
    newOrderIDs = newOrderIDs + getOrderValues(newOrders[x][0], "Id")
    nO_OrderLines = nO_OrderLines + get_orderLines(newOrders[x][0])
newOrderIDs = turnNoneToEmpty(newOrderIDs)
nO_OrderLines = turnNoneToEmpty(nO_OrderLines)

#print("\n")

## check for new orders
if newOrderIDs == []:
    print("\n\n\n\nKeine neuen Bestellungen")
    print("\n\n\n\n")
    sys.exit() ## ##

print("\n\n\n")

## Setzt das Acknowledgement auf neue Order. Der Status wechselt zu 'IN_PROGRESS' und die MON wird vergeben
#bestellNummer = int(read_config('import', 'merchant_order_no')[2:])
catch_409 = False
requests_check = True
while requests_check == True:
    takenMONs = []
    y=0
    z=0
    for x in range(len(newOrderIDs)):

        query = {"MerchantOrderNo": "O-" + str(bestellNummer), "OrderId": newOrderIDs[x]}

        #print("\n")

        retries = int(read_config('request_handling', 'retries'))
        timeout = float(read_config('request_handling', 'timeout_request')), float(read_config('request_handling', 'timeout_response'))
        attempts = []
        for attempt in range(1, retries + 1):
            try:
                response = requests.post(host + 'orders/acknowledge?apikey=' + apikey, json=query, timeout=timeout)
                break
            except (requests.ConnectionError, requests.Timeout) as e:
                print(f"! Attempt {attempt} failed on Acknowledgement: \n" + str({e}) + "\n")
                attempts.append("Attempt " + str(attempt) + ":\n")
                attempts.append(str({e}) + "\n\n")
                if attempt < retries:
                    time.sleep(1)
                else:
                    print("\n\n! All attempts failed")
                    parent_directory_1 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "Connection and Timeouts"
                    folder_path_1 = parent_directory_1 / logs_timestamp_1
                    folder_path_1.mkdir(parents=True, exist_ok=True)
                    parent_directory_2 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "Connection and Timeouts" / logs_timestamp_1
                    folder_path_2 = parent_directory_2 / logs_timestamp_2
                    folder_path_2.mkdir(parents=True, exist_ok=True)
                    custom_tmp_dir_6 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "Connection and Timeouts" / logs_timestamp_1 / logs_timestamp_2
                    custom_filename = "failed_connection_or_timeout.tmp"
                    custom_filepath = Path(os.path.join(custom_tmp_dir_6, custom_filename))
                    os.makedirs(custom_tmp_dir_6, exist_ok=True)
                    with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                        for i in range(0, len(attempts), 2):
                            tmp_file.write(str(attempts[i]))
                            tmp_file.write(str(attempts[i+1]))
                    if read_config('SMTP', 'toggle') == "on":
                        subject = "Failed Connection or Timeout on Acknowledgement at " + logs_timestamp_1 + "_" + logs_timestamp_2.replace(';', ':')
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
                    print("\n\n\n\n")
                    write_config('import', 'merchant_order_no', 'O-' + str(bestellNummer))
                    sys.exit() ## ##
            except (requests.exceptions.MissingSchema, requests.exceptions.InvalidURL) as e:
                print(f"! Invalid or missing URL (host) on Acknowledgement: \n" + str({e}))
                parent_directory_1 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "Invalid or missing URL (host)"
                folder_path_1 = parent_directory_1 / logs_timestamp_1
                folder_path_1.mkdir(parents=True, exist_ok=True)
                parent_directory_2 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "Invalid or missing URL (host)" / logs_timestamp_1
                folder_path_2 = parent_directory_2 / logs_timestamp_2
                folder_path_2.mkdir(parents=True, exist_ok=True)
                custom_tmp_dir_7 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "Invalid or missing URL (host)" / logs_timestamp_1 / logs_timestamp_2
                custom_filename = "invalid_or_missing_URL(host).tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_7, custom_filename))
                os.makedirs(custom_tmp_dir_7, exist_ok=True)
                with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                    tmp_file.write(str({e}))
                if read_config('SMTP', 'toggle') == "on":
                    subject = "Invalid or missing URL (host) on Acknowledgement at " + logs_timestamp_1 + "_" + logs_timestamp_2.replace(';', ':')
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
                print("\n\n\n\n")
                write_config('import', 'merchant_order_no', 'O-' + str(bestellNummer))
                sys.exit() ## ##

        #print("\n")

        try:
            print()
            print(str(response.json()))
        except ValueError:
            print()
            print(str(response.text))

        if int(str(response.status_code)[:1]) == 3:
            parent_directory_1 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "3 – Redirection"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "3 – Redirection" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_3 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "3 – Redirection" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = str(newOrderIDs[x]) + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_3, custom_filename))
            os.makedirs(custom_tmp_dir_3, exist_ok=True)
            index=1
            while custom_filepath.exists():
                custom_filename = str(newOrderIDs[x]) + "_" + str(index) + ".tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_3, custom_filename))
                os.makedirs(custom_tmp_dir_3, exist_ok=True)
                index+=1
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            if read_config('SMTP', 'toggle') == "on":
                subject = "CE_Acknowledgment – Redirection on Order-ID " + str(newOrderIDs[x])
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
        if int(str(response.status_code)[:1]) == 4:
            parent_directory_1 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "4 – Client error"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "4 – Client error" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_4 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "4 – Client error" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = str(newOrderIDs[x]) + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_4, custom_filename))
            os.makedirs(custom_tmp_dir_4, exist_ok=True)
            index=1
            while custom_filepath.exists():
                custom_filename = str(newOrderIDs[x]) + "_" + str(index) + ".tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_4, custom_filename))
                os.makedirs(custom_tmp_dir_4, exist_ok=True)
                index+=1
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            if read_config('SMTP', 'toggle') == "on":
                subject = "CE_Acknowledgment – Client error on Order-ID " + str(newOrderIDs[x])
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
            if response.json()["Message"] == "An order with the specified reference O-" + str(bestellNummer) + " already exists":
                catch_409 = True
                takenMONs.append("O-" + str(bestellNummer))
                y=y+nO_OrderLines[x]
        elif int(str(response.status_code)[:1]) == 5:
            parent_directory_1 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "5 – Server error"
            folder_path_1 = parent_directory_1 / logs_timestamp_1
            folder_path_1.mkdir(parents=True, exist_ok=True)
            parent_directory_2 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "5 – Server error" / logs_timestamp_1
            folder_path_2 = parent_directory_2 / logs_timestamp_2
            folder_path_2.mkdir(parents=True, exist_ok=True)
            custom_tmp_dir_5 = Path(read_config('directories', 'logs_import')) / "acknowledgement" / "5 – Server error" / logs_timestamp_1 / logs_timestamp_2
            custom_filename = str(newOrderIDs[x]) + ".tmp"
            custom_filepath = Path(os.path.join(custom_tmp_dir_5, custom_filename))
            os.makedirs(custom_tmp_dir_5, exist_ok=True)
            index=1
            while custom_filepath.exists():
                custom_filename = str(newOrderIDs[x]) + "_" + str(index) + ".tmp"
                custom_filepath = Path(os.path.join(custom_tmp_dir_5, custom_filename))
                os.makedirs(custom_tmp_dir_5, exist_ok=True)
                index+=1
            with open(custom_filepath, "w+", encoding='utf-8') as tmp_file:
                tmp_file.write(dump.dump_all(response).decode("utf-8"))
            if read_config('SMTP', 'toggle') == "on":
                subject = "CE_Acknowledgment – Server error on Order-ID " + str(newOrderIDs[x])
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
        else:
            if z == 0:
                custom_tmp_dir = read_config('directories', 'x.edp.ce')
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
                    nO_TotalInclVats = nO_TotalInclVats + getOrderValues(newOrders[i][0], "OriginalTotalInclVat")                                        #### ####
                    nO_PaymentMethods = nO_PaymentMethods + getOrderValues(newOrders[i][0], "PaymentMethod")
                    nO_PaymentReferenceNos = nO_PaymentReferenceNos + getOrderValues(newOrders[i][0], "PaymentReferenceNo")
                    nO_ShippingCosts = nO_ShippingCosts + getOrderValues(newOrders[i][0], "OriginalShippingCostsInclVat")                                #### ####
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
                    nO_UnitPrices = nO_UnitPrices + getLinesValues(newOrders[i][0], "OriginalUnitPriceInclVat")                                          #### ####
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

            custom_filename = "X.EDP.CE.O-" + str(bestellNummer) + ".tmp"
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
                #tmp_file.write("SFV|1|0|such|" + str(nO_GlobalChannelNames[x]) + "|\n")
                tmp_file.write("SFV|1|0|such|" + str(''.join(nO_GlobalChannelNames[x].split())) + "|\n")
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

    #print("\n\n")

    if catch_409 == True:
        print("\n\n\n")
        print("! Folgende Bestellnummern sind vergeben:\n")
        for item in takenMONs:
            print(item)
        print("\n\n\n")
        totalCount = getTotalCount("NEW")["TotalCount"]
        if totalCount == "exception":
            print("\n\n\n\n! Anfrage an neuen Bestellungen fehlgeschlagen")
            print("\n\n\n\n")
            write_config('import', 'merchant_order_no', 'O-' + str(bestellNummer))
            sys.exit() ## ##
        elif (totalCount % 100) > 0:
            pages = (totalCount // 100) + 1
        else:
            pages = totalCount // 100
        w, h = 1, pages
        newOrders = [[0 for x in range(w)] for y in range(h)]
        for x in range(pages):
            newOrders[x][0] = getOrders("NEW", x+1)
            if newOrders[0][0] == "exception":
                print("\n\n\n\n! Anfrage an neuen Bestellungen fehlgeschlagen")
                print("\n\n\n\n")
                write_config('import', 'merchant_order_no', 'O-' + str(bestellNummer))
                sys.exit() ## ##
        newOrderIDs = []
        nO_OrderLines = []
        for x in range(pages):
            newOrderIDs = newOrderIDs + getOrderValues(newOrders[x][0], "Id")
            nO_OrderLines = nO_OrderLines + get_orderLines(newOrders[x][0])
        newOrderIDs = turnNoneToEmpty(newOrderIDs)
        nO_OrderLines = turnNoneToEmpty(nO_OrderLines)
        print("\n\n")
        #print("Aktuelle Bestellnummer:           O-" + str(bestellNummer))
        #bestellNummer = int(input("Merchant Order No. (Bestellnummer): "))
        #print("\n")
        catch_409 = False
    else:
        print("\n\n\n\n")
        print("Neue Bestellungen wurden bestätigt und mit der iterierten Bestellnummer versehen")
        print("\n\n\n\n")
        write_config('import', 'merchant_order_no', 'O-' + str(bestellNummer))
        sys.exit() ## ##