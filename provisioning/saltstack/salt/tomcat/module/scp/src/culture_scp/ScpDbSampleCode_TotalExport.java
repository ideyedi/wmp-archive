
/******** DAMO API **********/
import com.penta.scpdb.*;
/******** DAMO API **********/

import java.util.*;
import java.io.*;
import java.text.*;

public class ScpDbSampleCode_TotalExport
{
  public static void main(String[] args) 
  {
    try 
    {
      String outKey1;
      String outKey2;
      String outKey3;
      String outKey4;
      String outKey5;
      String outKey6;

      int ret;
           
      String iniFilePath = "/opt/wmp-tcryptokey-api/scp/scpdb_agent.ini"; //scpdb_agent.ini fullpath

      ScpDbAgent agt = new ScpDbAgent();
      
      outKey1 = agt.ScpExportKey( iniFilePath, "CUL_KEY1", "AccountName" );
      outKey2 = agt.ScpExportKey( iniFilePath, "CUL_KEY2", "AccountName" );
      outKey3 = agt.ScpExportKey( iniFilePath, "CUL_KEY3", "AccountName" );
      outKey4 = agt.ScpExportKey( iniFilePath, "CUL_KEY4", "AccountName" );
      outKey5 = agt.ScpExportKey( iniFilePath, "CUL_KEY5", "AccountName" );
      outKey6 = agt.ScpExportKey( iniFilePath, "CUL_KEY6", "AccountName" );

      System.out.println("[java] ScpExportKey1 : " + outKey1);    
      System.out.println("[java] ScpExportKey2 : " + outKey2);    
      System.out.println("[java] ScpExportKey3 : " + outKey3);    
      System.out.println("[java] ScpExportKey4 : " + outKey4);    
      System.out.println("[java] ScpExportKey5 : " + outKey5);    
      System.out.println("[java] ScpExportKey6 : " + outKey6);    
/******** DAMO API **********/
    }
    catch (ScpDbAgentException e) 
    {
      System.out.println(e.toString());
      System.out.println(e.returnedValue());
    }
  }
}

