package com.ndaganiAgro.Model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
public class Sale {
   private  int saleId;
   private int userId;
   private LocalDateTime saleTime;
   private String paymentMethod;
   private String mpesaCode;
   private BigDecimal total;
   
   public Sale(int userId, LocalDateTime saleTime, String paymentMethod, String mpesaCode, BigDecimal total){
    this.userId = userId;
    this.saleTime = saleTime;
    this.paymentMethod = paymentMethod;
    this.mpesaCode = mpesaCode;
    this.total = total;

  }
   public Sale(int saleId, int userId, LocalDateTime saleTime, String paymentMethod, String mpesaCode, BigDecimal total){
    this.saleId = saleId;
    this.userId = userId;
    this.saleTime = saleTime;
    this.paymentMethod = paymentMethod;
    this.mpesaCode = mpesaCode;
    this.total = total;

}
public void setSaleId(int saleId){
    this.saleId = saleId;


}
public void setUserId(int userId){
    this.userId = userId;

}
public void  setSaleTime(LocalDateTime saleTime){
    this.saleTime = saleTime;
}
public void setPaymentMethod(String paymentMethod){
    this.paymentMethod = paymentMethod;
    
}
public void setMpesaCode(String mpesaCode){
    this.mpesaCode = mpesaCode;
}

public void setTotal(BigDecimal total){
    this.total = total;
}


public int getSaleId(){
   return this.saleId;
}
public int getuserId(){
    return this.userId;
}
public LocalDateTime getsaleTime(){
    return this.saleTime;
}

public String getpaymentmethod(){
    return this.paymentMethod;
}
public String getmpesaCode(){
    return this.mpesaCode;
}
public BigDecimal gettotalD(){
    return this.total;
}




    
}
