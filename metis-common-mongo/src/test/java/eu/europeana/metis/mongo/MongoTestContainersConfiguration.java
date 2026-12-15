package eu.europeana.metis.mongo;

import org.testcontainers.mongodb.MongoDBContainer;

public final class MongoTestContainersConfiguration {

  private static final MongoDBContainer MONGO = new MongoDBContainer("mongo:5.0.12").withReplicaSet();

  static {
    MONGO.start();
  }

  private MongoTestContainersConfiguration() {
  }

  public static String getReplicaSetUrl() {
    return MONGO.getReplicaSetUrl();
  }

  public static String getHost() {
    return MONGO.getHost();
  }

  public static int getPort() {
    return MONGO.getFirstMappedPort();
  }
}
