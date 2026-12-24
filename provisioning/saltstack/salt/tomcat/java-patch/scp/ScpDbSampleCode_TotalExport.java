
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
      String outKey;

      int ret;
           
      String iniFilePath = "/opt/wildfly/scp/scpdb_agent.ini"; //scpdb_agent.ini fullpath

      ScpDbAgent agt = new ScpDbAgent();
      
      outKey = agt.ScpExportKey( iniFilePath, "KEY1", "AccountName" );

      System.out.println("[java] ScpExportKey : " + outKey);    

/******** DAMO API **********/
    }
    catch (ScpDbAgentException e) 
    {
      System.out.println(e.toString());
      System.out.println(e.returnedValue());
    }
  }
}

