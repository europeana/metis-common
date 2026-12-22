package eu.europeana.metis.mongo.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import eu.europeana.corelib.solr.bean.impl.FullBeanImpl;
import eu.europeana.metis.mongo.MongoTestContainersConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class RecordDaoTransactionTest {

  private static MongoClient mongoClient;
  private static RecordDao recordDao;

  @BeforeAll
  static void setup() {
    mongoClient = MongoClients.create(MongoTestContainersConfiguration.getReplicaSetUrl());
    recordDao = new RecordDao(mongoClient, "transactionTest");
  }

  @AfterAll
  static void tearDown() {
    mongoClient.close();
  }

  @Test
  void commitsRecordAndReturnsCallbackResult() {
    final String recordAbout = "committedRecord";
    final String transactionResult = recordDao.withTransaction(transactionalRecordDao -> {
      final FullBeanImpl fullBean = new FullBeanImpl();
      fullBean.setAbout(recordAbout);
      transactionalRecordDao.getDatastore().save(fullBean);
      return "callbackResult";
    });

    assertEquals("callbackResult", transactionResult);
    assertTrue(recordDao.getRecord(recordAbout).isPresent());
  }

  @Test
  void rollsBackRecordAndPropagatesCallbackFailure() {
    final String recordAbout = "rolledBackRecord";
    final IllegalStateException callbackFailure = new IllegalStateException("callbackFailure");
    final IllegalStateException thrownException = assertThrows(IllegalStateException.class,
        () -> recordDao.withTransaction(transactionalRecordDao -> {
          final FullBeanImpl fullBean = new FullBeanImpl();
          fullBean.setAbout(recordAbout);
          transactionalRecordDao.getDatastore().save(fullBean);
          assertTrue(transactionalRecordDao.getRecord(recordAbout).isPresent());
          throw callbackFailure;
        }));

    assertSame(callbackFailure, thrownException);
    assertTrue(recordDao.getRecord(recordAbout).isEmpty());
  }
}
