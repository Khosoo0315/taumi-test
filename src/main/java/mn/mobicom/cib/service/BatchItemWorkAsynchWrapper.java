/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.service;

import java.util.List;
import javax.ejb.Asynchronous;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import mn.mobicom.cib.db.clone.dto.CustomerData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
@Asynchronous
@TransactionAttribute(TransactionAttributeType.NEVER)
public class BatchItemWorkAsynchWrapper {

    static private final Logger logger = LogManager.getLogger(BatchItemWorkAsynchWrapper.class);
    @EJB
    private SupplySenderService supplySenderService;

    public void doNewLeasingItems(List<CustomerData> itemsNewLeasing, String channel, String requestId, List<CustomerData> newLeasingSheet3) {
        try {
            supplySenderService.batchNewLeasingChunk(itemsNewLeasing, channel, newLeasingSheet3);
        } catch (Exception e) {
            logger.error(e);
        } finally {
            ThreadContext.remove("requestId");
        }
    }

    public void doPaymentReceivableItems(List<CustomerData> itemsPaymentReceivable, String channel, String requestId) {
        try {
            ThreadContext.put("requestId", requestId);
            supplySenderService.batchPaymentReceivableChunk(itemsPaymentReceivable, channel);
        } catch (Exception e) {
            logger.error(e);
        } finally {
            ThreadContext.remove("requestId");
        }
    }

    public void doNewReceivableItems(List<CustomerData> itemsNewReceivable, String channel, String requestId) {
        try {
            ThreadContext.put("requestId", requestId);
            supplySenderService.batchNewReceivableChunk(itemsNewReceivable, channel);
        } catch (Exception e) {
            logger.error(e);
        } finally {
            ThreadContext.remove("requestId");
        }
    }

    public void doClassChangeReceivableItems(List<CustomerData> itemsClassChangeReceivable, String channel, String requestId) {
        try {
            ThreadContext.put("requestId", requestId);
            supplySenderService.batchClassChangeReceivableChunk(itemsClassChangeReceivable, channel);
        } catch (Exception e) {
            logger.error(e);
        } finally {
            ThreadContext.remove("requestId");
        }
    }

    public void doClassChangeLeasingItems(List<CustomerData> itemsClassChangeLeasing, String channel, String requestId) {
        try {
            ThreadContext.put("requestId", requestId);
            supplySenderService.batchClassChangeLeasingChunk(itemsClassChangeLeasing, channel);
        } catch (Exception e) {
            logger.error(e);
        } finally {
            ThreadContext.remove("requestId");
        }
    }

    public void doPaymentLeasingItems(List<CustomerData> itemsPaymentLeasing, String channel, String requestId) {
        try {
            ThreadContext.put("requestId", requestId);
            supplySenderService.batchPaymentLeasingChunk(itemsPaymentLeasing, channel);
        } catch (Exception e) {
            logger.error(e);
        } finally {
            ThreadContext.remove("requestId");
        }
    }
}
