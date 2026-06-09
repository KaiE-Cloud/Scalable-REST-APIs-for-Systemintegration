# -*- coding: utf-8 -*-

import requests
import time
import sys
import os
from configobj import ConfigObj




## read config
def read_config(section, key):
    config = ConfigObj(os.path.realpath(sys.argv[0]).replace("sandbox.py", "config.ini"))
    config[section] = config.get(section, {})
    value = config[section][key]
    return value

## write config
def write_config(section, key, value):
    config = ConfigObj(os.path.realpath(sys.argv[0]).replace("sandbox.py", "config.ini"))
    config[section] = config.get(section, {})
    config[section][key] = value
    config.write()




# CE-REST
host = read_config('CE_REST', 'host')
apikey = read_config('CE_REST', 'apikey')




print("\n\n")

channelOrderNo = int(read_config('test_order', 'channel_order_no'))
check = False
while check == False:
    try:
        numberOfOrdersCopies = int(input("Number of Order Copies:          "))
        break
    except:
        print("\n ! Ungültige Eingabe\n")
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

    response = requests.post(host + "supportorder?apikey=" + apikey, json=query)
    if response.status_code == 429:
        if y == 0:
            print("\n")
            print("Kontingent für API-Aufrufe überschritten! Maximal 3 pro 1 min. zulässig")
            break
        else:
            print("\n\n")
            print("Kontingent für API-Aufrufe überschritten! Maximal 3 pro 1 min. zulässig")
            break

    #print("\n")
    print(str(response.json()))
    print()
    channelOrderNo = channelOrderNo + 1
    time.sleep(1)

print("\n")

write_config('test_order', 'channel_order_no', str(channelOrderNo))