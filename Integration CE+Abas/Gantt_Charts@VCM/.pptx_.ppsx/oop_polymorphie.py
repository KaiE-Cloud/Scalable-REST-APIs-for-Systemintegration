class Hund:
    def sprich(self):
        print("Wuff!")

class Katze:
    def sprich(self):
        print("Miau!")

def tier_spricht(tier):
    tier.sprich()

bonny = Hund()
bonny.sprich()
input()
genji = Katze()
genji.sprich()
input()

tier_spricht(Hund())
input()
tier_spricht(Katze())
input()