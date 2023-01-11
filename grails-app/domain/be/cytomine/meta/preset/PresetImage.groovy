package be.cytomine.meta.preset

/*
 * Copyright (c) 2009-2023. Authors: see NOTICE file.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import be.cytomine.CytomineDomain
import be.cytomine.Exception.CytomineException
import be.cytomine.image.ImageInstance
import be.cytomine.utils.JSONUtils

class PresetImage extends CytomineDomain implements Serializable {

    ImageInstance image
    Preset preset

    Double rotation
    Integer c
    Integer z
    Integer t

    static constraints = {
        rotation(nullable: true)
        c(nullable: true)
        z(nullable: true)
        t(nullable: true)
    }

    static PresetImage insertDataIntoDomain(def json, def domain = new PresetImage()) throws CytomineException {
        domain.id = JSONUtils.getJSONAttrLong(json, 'id', null)
        domain.created = JSONUtils.getJSONAttrDate(json, 'created')
        domain.updated = JSONUtils.getJSONAttrDate(json, 'updated')
        domain.deleted = JSONUtils.getJSONAttrDate(json, 'deleted')

        domain.image = JSONUtils.getJSONAttrDomain(json, 'image', new ImageInstance(), true)
        domain.preset = JSONUtils.getJSONAttrDomain(json, 'preset', new Preset(), true)

        domain.rotation = JSONUtils.getJSONAttrDouble(json, 'rotation', null)
        domain.c = JSONUtils.getJSONAttrInteger(json, 'c', null)
        domain.z = JSONUtils.getJSONAttrInteger(json, 'z', null)
        domain.t = JSONUtils.getJSONAttrInteger(json, 't', null)

        return domain
    }

    static def getDataFromDomain(PresetImage pi) {
        def returnArray = CytomineDomain.getDataFromDomain(pi)

        returnArray['image'] = pi.image.id
        returnArray['preset'] = pi.preset.id

        returnArray['rotation'] = pi.rotation
        returnArray['c'] = pi.c
        returnArray['z'] = pi.z
        returnArray['t'] = pi.t

        return returnArray
    }

    CytomineDomain container() {
        return preset.container()
    }
}
