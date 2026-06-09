# m: 12.03.2025 , TWEBER<E1>l
# Ermittlung der Bestände in einer Bestandsdatei fuer ELLOS
#
trap "" 2 3 15
# ****************************************************
# Hier Mandantendirectory hinterlegen
# ****************************************************
MANDANTDIR=/mnt1/abas/erp ; export MANDANTDIR
datum=$(date +%Y-%m-%d) ; export datum
umask 006
cd $MANDANTDIR
#zuerst die alte Datei ins Archiv schieben
mv /mnt1/abas/erp/win/owsync/ELLOS/BESTAND/BESTAND.VCM.CSV /mnt1/abas/erp/win/owsync/ELLOS/BESTAND/Archiv/BESTAND.VCM.$datum.csv
#
#
# Achtung : Äderung ab Version 7.6
#       . ./.eksenv     # bis 7.5
eval `sh ./denv.sh`     # ab  7.6
#
export HOMEDIR SPR TMP PFAD
PATH=$HOMEDIR/bin:$PATH
ARCH=`uname`; export ARCH
PATH=".:$HOMEDIR/$SPR:$HOMEDIR:$HOMEDIR/$ARCH:$HOMEDIR/bin/$SPR:$PATH"; export PATH
TERMINFO="$HOMEDIR/$ARCH/terminfo"
EDITOR=vi
ABSHOMEDIR= ; export ABSHOMEDIR
LOCHOMEDIR= ; export LOCHOMEDIR
ABSMANDDIR= ; export ABSMANDDIR
LOCMANDDIR= ; export LOCMANDDIR
#
# Zeile ab Version 7.6 entfernen
#       MANDANT=`mname.sh -n "$MANDANTDIR"`
#
DEFAULTTERM=reflect1
TERM=reflect1
export MANDANT TMP TERMINFO TERM DEFAULTTERM PS1 EDITOR # TSPR
LANG=C
LC_COLLATE=C   # ls [A-Z]* soll keine kleinbuchstabigen Dateien
LC_CTYPE=C     #    liefern!!
export LANG LC_COLLATE LC_TYPE
set >/tmp/x
# **********************************************
# hier das in EKS hinterlegte Passwort eintragen
# **********************************************
 EKSPASSWORT=batchuser ; export EKSPASSWORT
#
# ******************************************************************
# hier aufzurufendes Listengeneratorprogramm angeben
# ******************************************************************
#
batchlg.sh SELEKTION.BESTAND.ELLOS >> ausgabe 1> $MANDANTDIR/SELEKTION.BESTAND.ELLOS.PROT 2>> $MANDANTDIR/SELEKTION.BESTAND.ELLOS.FEHL
exit