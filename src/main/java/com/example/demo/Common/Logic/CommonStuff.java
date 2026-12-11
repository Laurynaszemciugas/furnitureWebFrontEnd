package com.example.demo.Common.Logic;

import org.springframework.stereotype.Service;
@Service

public class CommonStuff {

    SessionCrafter sessionCrafter;

    public CommonStuff() {
        this.sessionCrafter = new SessionCrafter();
    }





        public boolean isUserLoggedIn(){

            String JWT = sessionCrafter.extractSession("JWT",String.class);

            if(JWT == null || JWT.isEmpty()){
                return false;
            }

            return true;
        }

    }




