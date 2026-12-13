package com.example.inventory.service;

import com.example.inventory.dto.WarehouseRequest;
import com.example.inventory.dto.WarehouseResponse;
import com.example.inventory.entity.Warehouse;
import com.example.inventory.exception.WarehouseNotFoundException;
import com.example.inventory.exception.RepeatedWarehouseNameException;
import com.example.inventory.exception.WrongParameterException;
import com.example.inventory.mapper.WarehouseMapper;
import com.example.inventory.repository.WarehouseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WarehouseService {
    private final WarehouseRepository warehouseRepository;
    private final WarehouseMapper warehouseMapper;

    public WarehouseService(WarehouseRepository warehouseRepository, WarehouseMapper warehouseMapper) {
        this.warehouseRepository = warehouseRepository;
        this.warehouseMapper = warehouseMapper;
    }


    @Transactional
    public WarehouseResponse createWarehouse(WarehouseRequest warehouseRequest) {
        if (warehouseRepository.existsByNameIgnoreCase(warehouseRequest.name())) {
            throw new RepeatedWarehouseNameException(warehouseRequest.name());
        }
        Warehouse warehouse = warehouseRepository.save(warehouseMapper.toEntity(warehouseRequest));
        return warehouseMapper.toResponse(warehouse);
    }

    @Transactional(readOnly = true)
    public WarehouseResponse findById(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id).orElseThrow(() -> new WarehouseNotFoundException(id));
        return warehouseMapper.toResponse(warehouse);

    }

    @Transactional(readOnly = true)
    public Page<WarehouseResponse> findAll(int page, int size) {
        if (page <0 || size<=0){
            throw new WrongParameterException("invalid page and size input shouldn't be negative and be size must be more than 1");
        }
        int safeSize = Math.min(size,50);
        Sort sort = Sort.by("id").descending();
        Pageable pageable = PageRequest.of(page,safeSize,sort);
        Page<Warehouse> warehousePage = warehouseRepository.findAll(pageable);
        return warehousePage.map(warehouse -> warehouseMapper.toResponse(warehouse));

    }

    @Transactional
    public WarehouseResponse updatePatch(Long id, WarehouseRequest warehouseRequest) {
        Warehouse warehouse = warehouseRepository.findById(id).orElseThrow(() -> new WarehouseNotFoundException(id));
        boolean nameNotOk = warehouseRepository.existsByNameIgnoreCaseAndIdNot(warehouseRequest.name(), id);
        if (nameNotOk) {
            throw new RepeatedWarehouseNameException(warehouseRequest.name());
        }
        boolean hasLocation = warehouseRequest.location()!=null;
        if (hasLocation){
        warehouse.setName(warehouseRequest.name());
        warehouse.setLocation(warehouseRequest.location());}
        else {warehouse.setName(warehouseRequest.name());}
        Warehouse newWarehouse = warehouseRepository.save(warehouse);
        return warehouseMapper.toResponse(newWarehouse);
    }

    @Transactional
    public WarehouseResponse updatePut(Long id, WarehouseRequest warehouseRequest) {
        Warehouse warehouse = warehouseRepository.findById(id).orElseThrow(() -> new WarehouseNotFoundException(id));
        boolean nameNotOk = warehouseRepository.existsByNameIgnoreCaseAndIdNot(warehouseRequest.name(), id);
        if (nameNotOk) {
            throw new RepeatedWarehouseNameException(warehouseRequest.name());
        }
            warehouse.setName(warehouseRequest.name());
            warehouse.setLocation(warehouseRequest.location());

        Warehouse newWarehouse = warehouseRepository.save(warehouse);
        return warehouseMapper.toResponse(newWarehouse);
    }

    @Transactional
    public void deleteWarehouse(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id).orElseThrow(() -> new WarehouseNotFoundException(id));
        warehouseRepository.delete(warehouse);
    }
}
