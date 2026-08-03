CREATE KEYSPACE IF NOT EXISTS customers
  WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};

CREATE KEYSPACE IF NOT EXISTS products
  WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};

CREATE KEYSPACE IF NOT EXISTS orders
  WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};
