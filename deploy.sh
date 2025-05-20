#!/bin/bash

echo "Select deployment environment:"
echo "1) Production"
echo "2) Testnet"
read -p "Enter choice: " choice

if [ "$choice" -eq 1 ]; then
    echo "Deploying to Production..."
    mvn clean compile assembly:single
    docker build -t us-east4-docker.pkg.dev/orbital-concord-298917/eucrypt/partisia-contract-decoder-prod:latest .
    docker push us-east4-docker.pkg.dev/orbital-concord-298917/eucrypt/partisia-contract-decoder-prod

    echo "Identifying Production pods to delete..."
    pods=$(kubectl get pods | grep partisia-contract-decoder-prod | awk '{print $1}')
    for pod in $pods; do
        echo "Deleting pod $pod"
        kubectl delete pod $pod
    done
elif [ "$choice" -eq 2 ]; then
    echo "Deploying to Testnet..."
    mvn clean compile assembly:single
    docker build -t us-east4-docker.pkg.dev/orbital-concord-298917/eucrypt/partisia-contract-decoder:latest .
    docker push us-east4-docker.pkg.dev/orbital-concord-298917/eucrypt/partisia-contract-decoder

    echo "Identifying Testnet pods to delete..."
    pods=$(kubectl get pods | grep partisia-contract-decoder | grep -v partisia-contract-decoder-prod | awk '{print $1}')
    for pod in $pods; do
        echo "Deleting pod $pod"
        kubectl delete pod $pod
    done
else
    echo "Invalid choice. Exiting."
    exit 1
fi

mkdir tempJarDir
cd tempJarDir
jar xf ../out/artifacts/partisia_contract_decoder_jar/partisia-contract-decoder.jar
rm META-INF/*.SF META-INF/*.DSA
jar cfm ../target/your-new-jar-file.jar META-INF/MANIFEST.MF *
cd ..
rm -rf tempJarDir
docker build --platform=linux/amd64 -t us-east4-docker.pkg.dev/oddz-indexer/eucrypt/partisia-contract-decoder-prod:latest .
docker push us-east4-docker.pkg.dev/oddz-indexer/eucrypt/partisia-contract-decoder-prod:latest

docker build --platform=linux/amd64 -t us-east4-docker.pkg.dev/oddz-indexer/eucrypt/partisia-contract-decoder:latest .
docker push us-east4-docker.pkg.dev/oddz-indexer/eucrypt/partisia-contract-decoder:latest

