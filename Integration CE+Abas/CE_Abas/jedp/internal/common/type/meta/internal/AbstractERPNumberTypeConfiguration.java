package de.abas.ceks.jedp.internal.common.type.meta.internal;

import de.abas.ceks.jedp.internal.common.type.meta.ERPNumberTypeConfiguration;

public abstract class AbstractERPNumberTypeConfiguration implements ERPNumberTypeConfiguration {
   private final boolean decimalSeparatorAlwaysLocalized;
   private final boolean groupingSeparatorAlwaysShown;

   protected AbstractERPNumberTypeConfiguration(int dezmodus) {
      switch(dezmodus) {
      case 2:
         this.decimalSeparatorAlwaysLocalized = true;
         this.groupingSeparatorAlwaysShown = false;
         break;
      case 3:
         this.decimalSeparatorAlwaysLocalized = true;
         this.groupingSeparatorAlwaysShown = true;
         break;
      default:
         this.decimalSeparatorAlwaysLocalized = false;
         this.groupingSeparatorAlwaysShown = false;
      }

   }

   public final boolean isDecimalSeparatorAlwaysLocalized() {
      return this.decimalSeparatorAlwaysLocalized;
   }

   public final boolean isGroupingSeparatorAlwaysShown() {
      return this.groupingSeparatorAlwaysShown;
   }
}
