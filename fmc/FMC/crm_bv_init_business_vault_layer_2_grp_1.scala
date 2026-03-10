// Databricks notebook source
/*
 __     __          _ _                           _      __  ___  __   __   
 \ \   / /_ _ _   _| | |_ ___ ____   ___  ___  __| |     \ \/ _ \/ /  /_/   
  \ \ / / _` | | | | | __/ __|  _ \ / _ \/ _ \/ _` |      \/ / \ \/ /\      
   \ V / (_| | |_| | | |_\__ \ |_) |  __/  __/ (_| |      / / \/\ \/ /      
    \_/ \__,_|\__,_|_|\__|___/ .__/ \___|\___|\__,_|     /_/ \/_/\__/       
                             |_|                                            

Vaultspeed version: 5.7.2.9, generation date: 2024/11/27 16:02:15
DV_NAME: crm_dv - Release: crm_dv_R5_Main(5) - Comment: crm_dv_R5_Main - Release date: 2024/11/27 14:03:36
 */



import scala.concurrent.Await
import scala.concurrent.duration._
import scala.language.postfixOps
import scala.concurrent.{Future, Await}
import scala.concurrent.duration._
import scala.util.control.NonFatal


case class NotebookData(path: String, timeout: Int, parameters: Map[String, String] = Map.empty[String, String])

def parallelNotebooks(notebooks: Seq[NotebookData]): Future[Seq[String]] = {
  import scala.concurrent.{Future, blocking, Await}
  import java.util.concurrent.Executors
  import scala.concurrent.ExecutionContext
  import com.databricks.WorkflowException

  val numNotebooksInParallel = sys.env.get("FMC_CONCURRENCY").getOrElse("4").toInt
  // If you create too many notebooks in parallel the driver may crash when you submit all of the jobs at once. 
  // This code limits the number of parallel notebooks.
  implicit val ec = ExecutionContext.fromExecutor(Executors.newFixedThreadPool(numNotebooksInParallel))
  val ctx = dbutils.notebook.getContext()
  
  Future.sequence(
    notebooks.map { notebook => 
      Future {
        dbutils.notebook.setContext(ctx)
        if (notebook.parameters.nonEmpty)
          dbutils.notebook.run(notebook.path, notebook.timeout, notebook.parameters)
        else
          dbutils.notebook.run(notebook.path, notebook.timeout)
      }
      .recover {
        case NonFatal(e) => 
           println(s"ERROR in ${notebook.path}: ${e.getMessage}")
           throw e
      }
    }
  )
}

val notebookExtension = sys.env.get("FMC_NOTEBOOK_EXTENSION").getOrElse(".sql")
val timeout = sys.env.get("FMC_TIMEOUT").getOrElse("3600").toInt  // 1h timeout by default
val notebooks = Seq(
  NotebookData("../INIT/BUSINESS_VAULT_LAYER/bv_pit_monthly_organization_pit_init" + notebookExtension, timeout),
  NotebookData("../INIT/BUSINESS_VAULT_LAYER/bv_pit_monthly_contact_pit_init" + notebookExtension, timeout),
  NotebookData("../INIT/BUSINESS_VAULT_LAYER/bv_pit_monthly_opportunities_pit_init" + notebookExtension, timeout),
  NotebookData("../INIT/BUSINESS_VAULT_LAYER/bv_pit_monthly_leadfeeder_http_trail_pit_init" + notebookExtension, timeout),
  NotebookData("../INIT/BUSINESS_VAULT_LAYER/bv_pit_monthly_organization_organization_parentid_pit_init" + notebookExtension, timeout),
  NotebookData("../INIT/BUSINESS_VAULT_LAYER/bv_pit_monthly_contact_organization_pit_init" + notebookExtension, timeout),
  NotebookData("../INIT/BUSINESS_VAULT_LAYER/bv_pit_monthly_leadfeederhttptrail_organization_pit_init" + notebookExtension, timeout),
)

val res = parallelNotebooks(notebooks)

Await.result(res, notebooks.length * timeout seconds)
res.value

