# Getting Started

## Assessment — Spring Boot + PostgreSQL (Docker)

A Spring Boot application that runs on port 8090 and connects to a PostgreSQL database running in Docker.
The image is built with Maven (tests enabled) and tests use H2 so the build doesn’t need a live database.
At runtime, the app uses the docker Spring profile to connect to the db service.

### Prerequisites
* Docker & Docker Compose v2
* Optional: Java 21 + Maven (for running locally without Docker)

````
docker compose build

docker compose up

docker compose up -d

# clean up all docker images
docker compose down -v
````

### Swagger UI:

* [Swagger UI](http://localhost:8090/swagger-ui.html)
* [Swagger UI](http://localhost:8090/swagger-ui/index.html)

## BASE=/v1/products

### 1) Create a new product
```POST /v1/products/create```
```
curl -i -X POST "$BASE/create" \
  -H "Content-Type: application/json" \
  -d '{
        "name": "Laptop Pro 14",
        "description": "M2, 16GB RAM, 512GB",
        "price": 1899.99,
        "quantity": 7
      }'
```
* 201 Created on success, with a JSON body of the created product

### 2) List all products (non-paged)
```GET /v1/products/all```
```
curl -s "$BASE/all"
```

### 3) List products (paged & sortable)
```GET /v1/products?page={page}&size={size}[&sort=field,asc|desc]```
```
curl -s "$BASE?page=0&size=10&sort=name,asc"
```

### 4) Search products by name (case-insensitive)
```GET /v1/products/search?name={term}```
```
curl -s "$BASE/search?name=laptop"
```

### 5) Update product quantity
```PUT /v1/products/{id}/quantity```
```
curl -s -X PUT "$BASE/1/quantity" \
  -H "Content-Type: application/json" \
  -d '{ "quantity": 25 }'
```
* Body is a JSON matching ProductQuantityUpdateRequest (must contain quantity)

### 6) Delete product
```DELETE /v1/products/{id}```
```curl -i -X DELETE "$BASE/1"```
* 204 No Content on success

### 7) Inventory summary (totals, averages, out-of-stock)
```GET /v1/products/summary```
```curl -s "$BASE/summary"```


