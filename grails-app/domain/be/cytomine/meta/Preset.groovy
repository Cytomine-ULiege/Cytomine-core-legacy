package be.cytomine.meta

/*
 * Copyright (c) 2009-2022. Authors: see NOTICE file.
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
import be.cytomine.project.Project
import be.cytomine.security.SecUser
import be.cytomine.security.User
import be.cytomine.utils.JSONUtils

class Preset extends CytomineDomain implements Serializable {

    Project project
    User user
    ImageInstance image

    String adjustment
    String scale

    Integer min
    Integer max
    Integer brightness
    Integer contrast
    Double gamma
    Boolean inverse

    static constraints = {
        adjustment(nullable: false)
        scale(nullable: false)

        min(nullable: false)
        max(nullable: false)

        brightness(nullable: false)
        contrast(nullable: false)
        gamma(nullable: false)

        inverse(nullable: false)
    }

    static Preset insertDataIntoDomain(def json, def domain = new Preset()) throws CytomineException {
        domain.id = JSONUtils.getJSONAttrLong(json, 'id', null)
        domain.created = JSONUtils.getJSONAttrDate(json, 'created')
        domain.updated = JSONUtils.getJSONAttrDate(json, 'updated')
        domain.deleted = JSONUtils.getJSONAttrDate(json, 'deleted')

        domain.project = JSONUtils.getJSONAttrDomain(json, 'project', new Project(), true)
        domain.user = JSONUtils.getJSONAttrDomain(json, 'user', new User(), true)
        domain.image = JSONUtils.getJSONAttrDomain(json, 'image', new ImageInstance(), true)

        domain.adjustment = JSONUtils.getJSONAttrStr(json, 'adjustment', true)
        domain.scale = JSONUtils.getJSONAttrStr(json, 'scale', true)

        domain.min = JSONUtils.getJSONAttrInteger(json, 'min', 0)
        domain.max = JSONUtils.getJSONAttrInteger(json, 'max', 0)
        domain.brightness = JSONUtils.getJSONAttrInteger(json, 'brightness', 0)
        domain.contrast = JSONUtils.getJSONAttrInteger(json, 'contrast', 0)

        domain.gamma = JSONUtils.getJSONAttrDouble(json, 'gamma', 0.0)

        domain.inverse = JSONUtils.getJSONAttrBoolean(json, 'inverse', false)

        return domain
    }

    static def getDataFromDomain(Preset preset) {
        def returnArray = CytomineDomain.getDataFromDomain(preset)

        returnArray['project'] = preset.project.id
        returnArray['user'] = preset.user.id
        returnArray['image'] = preset.image.id

        returnArray['adjustment'] = preset.adjustment
        returnArray['scale'] = preset.scale
        returnArray['min'] = preset.min
        returnArray['max'] = preset.max
        returnArray['brightness'] = preset.brightness
        returnArray['contrast'] = preset.contrast
        returnArray['gamma'] = preset.gamma
        returnArray['inverse'] = preset.inverse

        return returnArray
    }

    CytomineDomain container() {
        return project.container();
    }
}
