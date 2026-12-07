package com.ndaganiAgro.Model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
public class Sale {
   private  int saleId;
   private int userId;
   private LocalDateTime saleTime;
   private String paymentMethod;
   private String mpesaCode;
   private BigDecimal totalDecimal;
   
   public Sale(int userId, LocalDateTime saleTime, String paymentMethod, String mpesaCode, BigDecimal totalDecimal){
    this.userId = userId;
    this.saleTime = saleTime;
    this.paymentMethod = paymentMethod;
    this.mpesaCode = mpesaCode;
    this.totalDecimal = totalDecimal;

  }
   public Sale(int saleId, int userId, LocalDateTime saleTime, String paymentMethod, String mpesaCode, BigDecimal totalDecimal){
    this.saleId = saleId;
    this.userId = userId;
    this.saleTime = saleTime;
    this.paymentMethod = paymentMethod;
    this.mpesaCode = mpesaCode;
    this.totalDecimal = totalDecimal;

}
public void setsaleId(int saleId){
    this.saleId = saleId;


}
public void setuserId(int userId){
    this.userId = userId;

}
public void  setsaleTime(LocalDateTime saleTime){
    this.saleTime = saleTime;
}
public void setpaymentMethod(String paymentMethod){
    this.paymentMethod = paymentMethod;
    
}
public void setmpesaCode(String mpesaCode){
    this.mpesaCode = mpesaCode;
}

public void settotalDcimal(BigDecimal totalDecimal){
    this.totalDecimal = totalDecimal;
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
public BigDecimal gettotalDecimal(){
    return this.totalDecimal;
}




    
}
