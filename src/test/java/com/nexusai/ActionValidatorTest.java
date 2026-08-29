package com.nexusai;

import com.nexusai.ai.*; import static org.junit.jupiter.api.Assertions.*; import org.junit.jupiter.api.Test;

class ActionValidatorTest {
 @Test void fallbackWhenNull(){ var c=new com.nexusai.config.NexusConfig("N",true,false,"world",0,0,0,0,0,true,40,1000,.5,.5,.5,.5,.5,.5,.5,.5,"x",false,"http://localhost","x",100,100,1,"m",128,.5,50,32,false,false,true,true,true,20,100,30); var v=new ActionValidator(c); assertEquals(Intent.CHAT,v.validate(null).intent()); }
}
