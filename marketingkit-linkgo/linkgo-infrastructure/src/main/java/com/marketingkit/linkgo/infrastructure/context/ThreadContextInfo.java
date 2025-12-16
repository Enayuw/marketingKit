package com.marketingkit.linkgo.infrastructure.context;


import com.marketingkit.linkgo.domain.auth.dto.auth.MarketingUserDetail;

public class ThreadContextInfo {
    static ThreadLocal<MarketingUserDetail> user = new ThreadLocal<MarketingUserDetail>();

    public static MarketingUserDetail getUser(){
        if(user !=null){
            return user.get();
        }
            throw new NullPointerException("No user context information");
    }

    public static void setUser(MarketingUserDetail userDetail){
        user.set(userDetail);
    }

    public static void removeUser(){
        if(user != null){
            user.remove();
        }
    }
}
