# m: 12.12.2023 TWEBER 
# Einlesen der Orders von Channelengine
#
trap "" 2 3 15
# ****************************************************
# Hier Mandantendirectory hinterlegen
# ****************************************************
MANDANTDIR=/mnt1/abas/erp ; export MANDANTDIR
umask 006
cd $MANDANTDIR
#
eval `sh ./denv.sh`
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
batchlg.sh IMPORT.ORDER.CE2ABAS > $MANDANTDIR/IMPORT.ORDER.CE2ABAS.PROT 2>> $MANDANTDIR/IMPORT.ORDER.CE2ABAS.FEHL
exit