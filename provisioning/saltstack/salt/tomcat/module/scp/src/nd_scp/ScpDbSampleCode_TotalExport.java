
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
      String outKey7;
      String outKey90;
      String outKey98;
      String outKey99;

      int ret;
           
      String iniFilePath = "/opt/nd-cryptokey-api/scp/scpdb_agent.ini"; //scpdb_agent.ini fullpath

      ScpDbAgent agt = new ScpDbAgent();
      
      outKey1 = agt.ScpExportKey( iniFilePath, "WMP_KEY1", "AccountName" );
      outKey2 = agt.ScpExportKey( iniFilePath, "WMP_KEY2", "AccountName" );
      outKey3 = agt.ScpExportKey( iniFilePath, "WMP_KEY3", "AccountName" );
      outKey4 = agt.ScpExportKey( iniFilePath, "WMP_KEY4", "AccountName" );
      outKey5 = agt.ScpExportKey( iniFilePath, "WMP_KEY5", "AccountName" );
      outKey6 = agt.ScpExportKey( iniFilePath, "WMP_KEY6", "AccountName" );
      outKey7 = agt.ScpExportKey( iniFilePath, "WMP_KEY7", "AccountName" );
      outKey90 = agt.ScpExportKey( iniFilePath, "WMP_KEY90", "AccountName" );
      outKey98 = agt.ScpExportKey( iniFilePath, "WMP_KEY98", "AccountName" );
      outKey99 = agt.ScpExportKey( iniFilePath, "WMP_KEY99", "AccountName" );
      

      System.out.println("[java] ScpExportKey1 : " + outKey1);    
      System.out.println("[java] ScpExportKey2 : " + outKey2);    
      System.out.println("[java] ScpExportKey3 : " + outKey3);    
      System.out.println("[java] ScpExportKey4 : " + outKey4);    
      System.out.println("[java] ScpExportKey5 : " + outKey5);    
      System.out.println("[java] ScpExportKey6 : " + outKey6);    
      System.out.println("[java] ScpExportKey7 : " + outKey7);    
      System.out.println("[java] ScpExportKey90 : " + outKey90);    
      System.out.println("[java] ScpExportKey98 : " + outKey98);    
      System.out.println("[java] ScpExportKey99 : " + outKey99);    
/******** DAMO API **********/
    }
    catch (ScpDbAgentException e) 
    {
      System.out.println(e.toString());
      System.out.println(e.returnedValue());
    }
  }
}

