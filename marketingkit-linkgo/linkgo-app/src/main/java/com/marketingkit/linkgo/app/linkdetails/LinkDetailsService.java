package com.marketingkit.linkgo.app.linkdetails;


import java.util.List;


public interface LinkDetailsService {
   /**
    * Get SMS Templates
    */
   List<String> getSmsTemplates(String apiCode);

}
