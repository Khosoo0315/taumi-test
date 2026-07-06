/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.service;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import mn.mobicom.cib.config.ConfigController;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import mn.mobicom.cib.db.clone.DBWork;
import static mn.mobicom.cib.db.clone.DBWork.baddeptReceivablePayment;
import static mn.mobicom.cib.db.clone.DBWork.newUserInformationReceivable;
import static mn.mobicom.cib.db.clone.DBWork.partialReceivablePayment;
import static mn.mobicom.cib.db.clone.DBWork.partialReceivablePaymentEight;
import static mn.mobicom.cib.db.clone.DBWork.receivableClassChange;
import static mn.mobicom.cib.db.clone.DBWork.receivablePayment;
import static mn.mobicom.cib.db.clone.DBWork.receivablePaymentSeven;
import mn.mobicom.cib.db.clone.MiddleMan;
import mn.mobicom.cib.db.clone.dto.CustomerData;
import org.apache.logging.log4j.ThreadContext;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NEVER)
public class BatchWorkerService {

    @EJB
    BatchItemWorkAsynchWrapper batchItemWorkAsynchWrapper;

    @EJB
    MiddleMan middleman;

    @EJB
    private ConfigController cfg;

    static private final Logger logger = LogManager.getLogger(BatchWorkerService.class);

    static private final String WORK_TYPE_NEW_LEASING = "NLSG";
    static private final String WORK_TYPE_PAYMENT_RECEIVABLE = "PRCL";
    static private final String WORK_TYPE_CLASS_CHANGE_RECEIVABLE = "CCR";
    static private final String WORK_TYPE_NEW_RECEIVABLE = "NR";
    static private final String WORK_TYPE_PAYMENT_LEASING = "PL";
    static private final String WORK_TYPE_CLASS_CHANGE_LEASING = "CCL";

    static private final Random randomSequence = new Random();

    private String generateBaseRequestId(String type) {
        // NLSGyyMMddHHmmRR
        // NLSGyyMMddHHmmRR___
        // NLSG - new, LSGP - leasing payment, LGCC - leasing class change
        SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmm");
        return String.format("%s%s%02d", type, sdf.format(new Date()), randomSequence.nextInt(100));
    }

    static private final class IndexCounter {

        final String requestId;
        int index = 0;

        public IndexCounter(String requestId) {
            this.requestId = requestId;
        }

        synchronized String getNextThreadRequestId() {
            return String.format("%s_%so", requestId, ++index);
        }

    }

    public void doBatchNewLeasing(String channel) {

        List<CustomerData> leasingItems = new LinkedList<>();
        List<CustomerData> customerDatasNewLeasing = new LinkedList<>();
        final int dbPagelimit = cfg.getInteger("PAGE_LIMIT");
        final int chunkLimit = cfg.getInteger("CHUNK_LIMIT");
        int offset = 0;
        String requestId = generateBaseRequestId(WORK_TYPE_NEW_LEASING);
        logger.debug("Local requestId: " + requestId);

        ThreadContext.put("requestId", requestId);
        IndexCounter index = new IndexCounter(requestId);
        do {
            try {
                leasingItems = middleman.leasingNew(String.valueOf(offset), String.valueOf(dbPagelimit));
                if (!leasingItems.isEmpty()) {
                    customerDatasNewLeasing = middleman.leasingNew2();
                }
                asychChunkedWorkerNewLeasing(chunkItems(leasingItems, chunkLimit), channel, index, customerDatasNewLeasing);
                offset += dbPagelimit;
            } catch (Exception e) {
                logger.error("middleman ", e);
            }
        } while (leasingItems.size() > 0);

    }

    private List<List<CustomerData>> chunkItems(List<CustomerData> Items, int chunkLimit) {
        List<List<CustomerData>> chunkedItemList = new LinkedList<>();
        for (int i = 0; i < Items.size(); i += chunkLimit) {
            int highEndpoint = i + chunkLimit;
            if (highEndpoint > Items.size()) {
                highEndpoint = Items.size();
            }
            chunkedItemList.add(Items.subList(i, highEndpoint));
        }
        return chunkedItemList;
    }

    private void asychChunkedWorkerNewLeasing(List<List<CustomerData>> chunkedItems, String channel, IndexCounter index, List<CustomerData> newLeasingSheet3) {
        for (List<CustomerData> chunkedItem : chunkedItems) {
            batchItemWorkAsynchWrapper.doNewLeasingItems(chunkedItem, channel, index.getNextThreadRequestId(), newLeasingSheet3);
        }
    }

    public void doBatchPaymentReceivable(String channel) {
        List<CustomerData> recItems = new LinkedList<>();
        final int dbPagelimit = cfg.getInteger("PAGE_LIMIT");
        final int chunkLimit = cfg.getInteger("CHUNK_LIMIT");
        int offset = 0;

        String requestId = generateBaseRequestId(WORK_TYPE_PAYMENT_RECEIVABLE);
        logger.debug("Local requestId: " + requestId);

        ThreadContext.put("requestId", requestId);
        IndexCounter index = new IndexCounter(requestId);

        do {
            try {
                recItems = middleman.receivablePayment(String.valueOf(offset), String.valueOf(dbPagelimit));
                recItems.addAll(middleman.receivablePayment2(String.valueOf(offset), String.valueOf(dbPagelimit)));
                recItems.addAll(middleman.receivablePayment3(String.valueOf(offset), String.valueOf(dbPagelimit)));
                recItems.addAll(middleman.receivablePayment4(String.valueOf(offset), String.valueOf(dbPagelimit)));
                recItems.addAll(middleman.receivablePayment5(String.valueOf(offset), String.valueOf(dbPagelimit)));
                logger.debug("item size:" + recItems.size());
                asychChunkedWorkerPaymentReceivable(chunkItems(recItems, chunkLimit), channel, index);
                logger.debug("offset : " + offset);
                logger.debug("chunkLimit : " + chunkLimit);
                logger.debug("dbPagelimit : " + dbPagelimit);
                offset += dbPagelimit;
            } catch (Exception e) {
                logger.error("middleman error ", e);
            }
        } while (recItems.size() > 0);

    }

    private void asychChunkedWorkerPaymentReceivable(List<List<CustomerData>> chunkedItems, String channel, IndexCounter index) {
        for (List<CustomerData> chunkedItem : chunkedItems) {
            batchItemWorkAsynchWrapper.doPaymentReceivableItems(chunkedItem, channel, index.getNextThreadRequestId());
        }
    }

    public void doBatchNewReceivable(String channel) {
        List<CustomerData> recItems = new LinkedList<>();
        final int dbPagelimit = cfg.getInteger("PAGE_LIMIT");
        final int chunkLimit = cfg.getInteger("CHUNK_LIMIT");
        int offset = 0;

        String requestId = generateBaseRequestId(WORK_TYPE_NEW_RECEIVABLE);
        logger.debug("Local requestId: " + requestId);

        ThreadContext.put("requestId", requestId);
        IndexCounter index = new IndexCounter(requestId);
        do {
            try {
                recItems = middleman.receivableNewCustomer(String.valueOf(offset), String.valueOf(dbPagelimit));
                logger.debug("new receivable size:" + recItems.size());
                asychChunkedWorkerNewReceivable(chunkItems(recItems, chunkLimit), channel, index);
                offset += dbPagelimit;
            } catch (Exception e) {
                logger.error("dbclone sql ", e);
            }
        } while (recItems.size() > 0);

    }

    private void asychChunkedWorkerNewReceivable(List<List<CustomerData>> chunkedItems, String channel, IndexCounter index) {
        for (List<CustomerData> chunkedItem : chunkedItems) {
            batchItemWorkAsynchWrapper.doNewReceivableItems(chunkedItem, channel, index.getNextThreadRequestId());
        }
    }

    public void doBatchClassChangeReceivable(String channel) {
        List<CustomerData> recItems = new LinkedList<>();
        final int dbPagelimit = cfg.getInteger("PAGE_LIMIT");
        final int chunkLimit = cfg.getInteger("CHUNK_LIMIT");
        int offset = 0;

        String requestId = generateBaseRequestId(WORK_TYPE_CLASS_CHANGE_RECEIVABLE);
        logger.debug("Local requestId: " + requestId);
        ThreadContext.put("requestId", requestId);
        IndexCounter index = new IndexCounter(requestId);
        do {
            try {
                recItems = middleman.receivableClassChange(String.valueOf(offset), String.valueOf(dbPagelimit));
                logger.debug("item size:" + recItems.size());
                asychChunkedWorkerClassChangeReceivable(chunkItems(recItems, chunkLimit), channel, index);
                logger.debug("offset : " + offset);
                logger.debug("chunkLimit : " + chunkLimit);
                logger.debug("dbPagelimit : " + dbPagelimit);
                offset += dbPagelimit;
            } catch (Exception e) {
                logger.error("middleman error ", e);
            }
        } while (recItems.size() > 0);

    }

    private void asychChunkedWorkerClassChangeReceivable(List<List<CustomerData>> chunkedItems, String channel, IndexCounter index) {
        for (List<CustomerData> chunkedItem : chunkedItems) {
            batchItemWorkAsynchWrapper.doClassChangeReceivableItems(chunkedItem, channel, index.getNextThreadRequestId());
        }
    }

    public void doBatchClassChangeLeasing(String channel) {
        List<CustomerData> recItems = new LinkedList<>();
        final int dbPagelimit = cfg.getInteger("PAGE_LIMIT");
        final int chunkLimit = cfg.getInteger("CHUNK_LIMIT");
        int offset = 0;

        String requestId = generateBaseRequestId(WORK_TYPE_CLASS_CHANGE_LEASING);
        logger.debug("Local requestId: " + requestId);
        ThreadContext.put("requestId", requestId);
        IndexCounter index = new IndexCounter(requestId);
        do {
            try {
                recItems = middleman.leasingClassChange(String.valueOf(offset), String.valueOf(dbPagelimit));
                logger.debug("item size:" + recItems.size());
                asychChunkedWorkerClassChangeLeasing(chunkItems(recItems, chunkLimit), channel, index);
                logger.debug("offset : " + offset);
                logger.debug("chunkLimit : " + chunkLimit);
                logger.debug("dbPagelimit : " + dbPagelimit);
                offset += dbPagelimit;
            } catch (Exception e) {
                logger.error("dbclone sql ", e);
            }
        } while (recItems.size() > 0);

    }

    private void asychChunkedWorkerClassChangeLeasing(List<List<CustomerData>> chunkedItems, String channel, IndexCounter index) {
        for (List<CustomerData> chunkedItem : chunkedItems) {
            batchItemWorkAsynchWrapper.doClassChangeLeasingItems(chunkedItem, channel, index.getNextThreadRequestId());
        }
    }

    public void doBatchPaymentLeasing(String channel) {
        List<CustomerData> recItems = new LinkedList<>();
        final int dbPagelimit = cfg.getInteger("PAGE_LIMIT");
        final int chunkLimit = cfg.getInteger("CHUNK_LIMIT");
        int offset = 0;

        String requestId = generateBaseRequestId(WORK_TYPE_PAYMENT_LEASING);
        logger.debug("Local requestId: " + requestId);
        ThreadContext.put("requestId", requestId);
        IndexCounter index = new IndexCounter(requestId);
        do {
            try {
                recItems = middleman.leasingPayment(String.valueOf(offset), String.valueOf(dbPagelimit));
                recItems.addAll(middleman.leasingPaymentTermination(String.valueOf(offset), String.valueOf(dbPagelimit)));
                logger.debug("item size:" + recItems.size());
                asychChunkedWorkerPaymentLeasing(chunkItems(recItems, chunkLimit), channel, index);
                logger.debug("offset : " + offset);
                logger.debug("chunkLimit : " + chunkLimit);
                logger.debug("dbPagelimit : " + dbPagelimit);
                offset += dbPagelimit;
            } catch (Exception e) {
                logger.error("dbclone sql 1 : ", e);
            }
        } while (recItems.size() > 0);

    }

    private void asychChunkedWorkerPaymentLeasing(List<List<CustomerData>> chunkedItems, String channel, IndexCounter index) {
        for (List<CustomerData> chunkedItem : chunkedItems) {
            batchItemWorkAsynchWrapper.doPaymentLeasingItems(chunkedItem, channel, index.getNextThreadRequestId());
        }
    }
}
